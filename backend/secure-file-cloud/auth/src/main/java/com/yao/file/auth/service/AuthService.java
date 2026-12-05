package com.yao.file.auth.service;


import com.alibaba.fastjson2.JSON;
import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yao.file.auth.common.MapStructAuth;
import com.yao.file.auth.model.LoginEntity;
import com.yao.file.auth.model.dto.*;
import com.yao.file.auth.model.vo.LoginInfoVo;
import com.yao.file.auth.model.vo.LoginVo;
import com.yao.file.utils.MaskUtil;
import com.yao.file.utils.RandomUtil;
import com.yao.file.utils.enums.ErrorCode;
import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.error.BaseError;
import com.yao.file.utils.logger.GetLogger;
import com.yao.file.utils.token.SecretKeyCreate;
import com.yao.file.utils.token.TokenCreate;
import com.yao.file.utils.token.TokenParse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Duration;
import java.util.Objects;
import java.util.Set;

/**
 * 服务类
 */
//验证码还缺redis，注册时判断验证码也要redis
@Service
public class AuthService extends ServiceImpl<UserMapper, LoginEntity> implements UserIService{
    private static final Logger B_LOGGER= GetLogger.getBusinessLogger();

    private final BCryptPasswordEncoder encoder;    // 密码加密
    private final StringRedisTemplate stringRedisTemplate;
    private final MinioClient minioClient;
    private final Client client;
    private final MapStructAuth mapStructAuth;

    @Value("${pnvs.sign-name}")
    private String signName;
    @Value("${pnvs.template-code}")
    private String templateCode;
    @Value("${pnvs.code-ttl}")
    private Long codeTtl;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${avatar.name}")
    String avatarDefaultName;
    @Value("${avatar.content-type}")
    String contentTypeDefault;

    public AuthService(BCryptPasswordEncoder encoder, Client client,StringRedisTemplate stringRedisTemplate, MapStructAuth mapStructAuth,
                       MinioClient minioClient) {
        this.encoder = encoder;
        this.stringRedisTemplate = stringRedisTemplate;
        this.mapStructAuth = mapStructAuth;
        this.client = client;
        this.minioClient = minioClient;
    }

    //手机号注册或登录
    @Transactional
    public LoginVo createUser(HttpServletResponse response,PhoneLoginDto phoneLoginDto) throws Exception {
        String phone = phoneLoginDto.getPhone();
        String code = phoneLoginDto.getCode();
        String role = phoneLoginDto.getRole();

        B_LOGGER.info("用户请求注册或登录,手机号：{}", phone);

        if(verifyCode(phone, code)){
            throw new BaseError(ErrorCode.CODE_ERROR);
        }

        LoginEntity user= lambdaQuery().eq(LoginEntity::getPhone, phone).one();

        if(user==null){
            B_LOGGER.info("用户不存在正在注册");

            String username= RandomUtil.randomNumber(12);
            String password= RandomUtil.randomString(18);
            String nickname= RandomUtil.randomString(6);

            //IdType.ID id值在构建好对象时就生成了，不依赖数据库
            user= LoginEntity.builder()
                    .username(username)
                    .password(encoder.encode(password))
                    .nickname(nickname)
                    .avatar(avatarDefaultName)
                    .contentType(contentTypeDefault)
                    .phone(phone)
                    .build();

            if(!save(user)) throw new BaseError(ErrorCode.CREATE_ERROR);
        }

        setCookie(response, null); // 确保无旧refresh_token

        Long id= user.getId();

        SecretKey key = SecretKeyCreate.createSecretKey();  // 生成密钥对象
        String accessToken = TokenCreate.createToken(id, key, NumConstant.ACC_T_TIME, role); // 生成access_token
        String refreshToken = TokenCreate.createToken(id, key, NumConstant.REF_T_TIME, role); // 生成refresh_token

        B_LOGGER.info("双token生成成功 ");

        setCookie(response, refreshToken); // 将refresh_token写入HttpOnly cookie中

        return LoginVo.builder()
                .accessToken(accessToken)
                .build();
    }

    //手机号发送验证码
    public void sendCode(String phone) throws Exception {
        B_LOGGER.info("用户请求发送验证码,手机号：{}", phone);

        SendSmsVerifyCodeRequest req=new SendSmsVerifyCodeRequest()
                .setPhoneNumber(phone)
                .setCountryCode("86")
                .setSignName(signName)
                .setTemplateCode(templateCode)
                .setValidTime(codeTtl)
                .setTemplateParam("{\"code\":\"##code##\",\"min\":\""+codeTtl/60+"\"}");

        SendSmsVerifyCodeResponse resp = client.sendSmsVerifyCode(req);

        if(resp.getBody()==null || !"OK".equals(resp.getBody().getCode())){
            throw new BaseError(ErrorCode.CODE_SEND_ERROR);
        }
    }

    //验证验证码
    private boolean verifyCode(String phone, String code) throws Exception {
        CheckSmsVerifyCodeRequest req= new CheckSmsVerifyCodeRequest()
                .setPhoneNumber(phone)
                .setVerifyCode(code);

        CheckSmsVerifyCodeResponse resp = client.checkSmsVerifyCode(req);

        return resp.getBody() == null || !"OK".equals(resp.getBody().getCode()) || !"PASS".equals(resp.getBody().getModel().getVerifyResult());
    }

    //用户名登录
    public LoginVo login(HttpServletResponse response, LoginDto loginDto) {
        String username = loginDto.getUsername();
        B_LOGGER.info("用户请求登录,用户名：{}", username);

        LoginEntity user= lambdaQuery().eq(LoginEntity::getUsername, username)
                .one();

        B_LOGGER.info("用户请求登录,用户");

        if(user==null){
            throw new BaseError(ErrorCode.USERNAME_ERROR);
        }

        //原文和密文比对
        if(!encoder.matches(loginDto.getPassword(), user.getPassword())){
            throw new BaseError(ErrorCode.PASSWORD_ERROR);
        }

        setCookie(response, null); // 确保无旧refresh_token

        Long id= user.getId();
        String role=loginDto.getRole();

        SecretKey key = SecretKeyCreate.createSecretKey();  // 生成密钥对象
        String accessToken = TokenCreate.createToken(id, key, NumConstant.ACC_T_TIME, role); // 生成access_token
        String refreshToken = TokenCreate.createToken(id, key, NumConstant.REF_T_TIME, role); // 生成refresh_token

        B_LOGGER.info("双token生成成功");

        setCookie(response, refreshToken); // 将refresh_token写入HttpOnly cookie中

        return LoginVo.builder()
                .accessToken(accessToken)
                .build();
    }

    //修改密码
    @Transactional
    public void changePassword(ChangePasswordDto changePasswordDto) throws Exception {
        String phone= changePasswordDto.getPhone();
        String newPassword= changePasswordDto.getNewPassword();
        String username= changePasswordDto.getUsername();

        B_LOGGER.info("开始修改密码,username:{}", username);

        if(!Objects.equals(newPassword, changePasswordDto.getConfirmPassword())) throw new BaseError(ErrorCode.PASSWORD_CHECK_ERROR);

        if(verifyCode(phone, changePasswordDto.getCode())) throw new BaseError(ErrorCode.CODE_ERROR);

        boolean result = lambdaUpdate().eq(LoginEntity::getUsername, username)
                .eq(LoginEntity::getPhone, phone)
                .set(LoginEntity::getPassword, encoder.encode(newPassword))
                .update();

        if(!result){
            LoginEntity loginEntity = lambdaQuery().eq(LoginEntity::getUsername, username).one();

            if(loginEntity == null) throw new BaseError(ErrorCode.USERNAME_ERROR);

            if(!Objects.equals(phone, loginEntity.getPhone())) throw new BaseError(ErrorCode.PHONE_ERROR);

            throw new BaseError(ErrorCode.UPDATE_ERROR);
        }
    }

    //修改绑定手机号
    @CacheEvict(value = "loginInfo", key = "#userId")
    public void changePhone(Long userId,ChangePhoneDto changePhoneDto) throws Exception {
        B_LOGGER.info("开始修改绑定手机号,userId:{}", userId);

        String phone= changePhoneDto.getPhone();

        String key= NumConstant.USER_INFO_PREFIX+userId;

        if(verifyCode(phone, changePhoneDto.getCode())) throw new BaseError(ErrorCode.CODE_ERROR);

        try {
            boolean result = lambdaUpdate().eq(LoginEntity::getId, userId)
                    .set(LoginEntity::getPhone, phone)
                    .update();

            if (!result) throw new BaseError(ErrorCode.UPDATE_ERROR);

            stringRedisTemplate.delete(key);
        } catch (DuplicateKeyException e) {
            throw new BaseError(ErrorCode.PHONE_EXIST_ERROR);
        }
    }

    //刷新access_token
    public LoginVo refreshAccessToken(HttpServletResponse response,String refreshToken) {
        B_LOGGER.info("开始刷新access_token");

        try{
            SecretKey key = SecretKeyCreate.createSecretKey();  // 生成密钥对象

            Claims claims = TokenParse.parseToken(refreshToken, key);

            B_LOGGER.info("refreshToken解析成功,id:{}", claims.get(NumConstant.T_ID, Long.class));

            String accessToken = TokenCreate.createToken(claims.get(NumConstant.T_ID, Long.class), key, NumConstant.ACC_T_TIME, claims.get(NumConstant.T_ROLE, String.class)); //生成accessToken

            return LoginVo.builder().accessToken(accessToken).build();
        } catch (ExpiredJwtException e) {
            // refreshToken 过期 → 清 cookie ✅ 合理
            setCookie(response, null);

            throw new BaseError(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException e) {
            // 签名不对/被篡改 → 清 cookie ✅ 合理
            setCookie(response, null);

            throw new BaseError(ErrorCode.TOKEN_INVALID);
        } catch (Exception e) {
            // 其他异常（DB/Redis/未知）→ 不清 cookie，只记日志
            throw new BaseError(ErrorCode.UNKNOWN_ERROR);
        }
    }

    //读取用户注册信息
    @Cacheable(value = "loginInfo", key = "#userId")
    public LoginInfoVo getLoginInfo(Long userId){
        B_LOGGER.info("开始读取用户注册信息,userId:{}", userId);

        String key= NumConstant.USER_INFO_PREFIX+userId;

        String value = stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseObject(value, LoginInfoVo.class);

        LoginEntity loginEntity = lambdaQuery().eq(LoginEntity::getId, userId).one();

        LoginInfoVo loginInfoVo = mapStructAuth.toVo(loginEntity);

        loginInfoVo.setPhone(MaskUtil.mask(loginInfoVo.getPhone(), 3, 4, 3));

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(loginInfoVo), Duration.ofHours(5));

        return loginInfoVo;
    }

    //获取头像
    public void getAvatar(HttpServletResponse response, Long userId) throws MinioException, IOException {
        B_LOGGER.info("开始获取头像,userId:{}", userId);

        LoginEntity loginEntity =lambdaQuery().eq(LoginEntity::getId, userId).one();

        String avatar = loginEntity.getAvatar();
        String contentType = loginEntity.getContentType();

        try(InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucketName)
                .object(avatar)
                .build())){
            response.setContentType(contentType);
            response.setHeader("Content-Disposition", "inline");  // inline = 显示，不下载

            OutputStream httpOut = response.getOutputStream();

            byte[] buf = new byte[8192];

            int len;

            while ((len = inputStream.read(buf)) != -1) {
                httpOut.write(buf, 0, len);   // 读一点、写一点，边流边发
            }

            httpOut.flush();
        } catch(ErrorResponseException e){
            getDefaultAvatar(response);
        }
    }

    //返回默认头像
    public void getDefaultAvatar(HttpServletResponse response) throws IOException,MinioException {
        B_LOGGER.info("开始返回默认头像");

        try(InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(bucketName)
                .object(avatarDefaultName)
                .build())){
            response.setContentType(contentTypeDefault);
            response.setHeader("Content-Disposition", "inline");  // inline = 显示，不下载

            OutputStream httpOut = response.getOutputStream();

            byte[] buf = new byte[8192];

            int len;

            while ((len = inputStream.read(buf)) != -1) {
                httpOut.write(buf, 0, len);   // 读一点、写一点，边流边发
            }

            httpOut.flush();
        }
    }

    //修改用户头像
    public void changeAvatar(Long userId, MultipartFile file,String uid) throws IOException,MinioException {
        B_LOGGER.info("开始修改用户头像,userId:{}", userId);

        String filename= file.getOriginalFilename(); // 获取文件名

        String suffix = StringUtils.getFilenameExtension(filename); // 获取文件后缀

        if(suffix==null) throw new BaseError(ErrorCode.FILE_ERROR);

        if(!Set.of("jpg", "png", "jpeg").contains(suffix.toLowerCase())) throw new BaseError(ErrorCode.NOT_SUPPORT);

        String avatar=NumConstant.AVATAR_PREFIX+'/'+userId+'/'+uid+'.'+suffix;

        String contentType = file.getContentType(); // 获取文件类型

        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucketName)
                .stream(file.getInputStream(), file.getSize(), (long) -1)
                .object(avatar)
                .contentType(contentType)
                .build());

        boolean result= lambdaUpdate().eq(LoginEntity::getId, userId)
                .set(LoginEntity::getAvatar, avatar)
                .set(LoginEntity::getContentType, contentType)
                .update();

        if(!result) {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(avatar)
                    .build());

            throw new BaseError(ErrorCode.UPDATE_ERROR);
        }
    }

    //修改用户信息
    @CacheEvict(value = "loginInfo", key = "#userId")
    public void changeInfo(Long userId, ChangeInfoDto changeInfoDto) {
        B_LOGGER.info("开始修改用户信息,userId:{}", userId);

        String key= NumConstant.USER_INFO_PREFIX+userId;

        boolean result=lambdaUpdate().eq(LoginEntity::getId, userId)
                .set(LoginEntity::getNickname, changeInfoDto.getNickname())
                .update();

        if(!result) throw new BaseError(ErrorCode.UPDATE_ERROR);

        stringRedisTemplate.delete(key);
    }

    //将长token|null 写入HttpOnly cookie中
    private void setCookie(HttpServletResponse response, String refreshToken) {
        B_LOGGER.info("开始设置cookie,refreshToken:{}", refreshToken);

        ResponseCookie cookie = ResponseCookie.from(NumConstant.REF_T_NAME, refreshToken)
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(Duration.ofDays(1))
                .sameSite("Lax")
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
