package com.yao.file.auth.control;

import com.yao.file.auth.model.dto.*;
import com.yao.file.auth.model.vo.LoginInfoVo;
import com.yao.file.auth.model.vo.LoginVo;
import com.yao.file.auth.service.AuthService;
import com.yao.file.utils.Result;
import com.yao.file.utils.enums.NumConstant;
import io.minio.errors.MinioException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 控制器
 */
@RestController
@RequestMapping("/file/auth")
@Validated
public class IController {
    private final AuthService authService;

    public IController(AuthService authService) {
        this.authService = authService;
    }

    //手机号登录或注册
    @PostMapping("/loginByPhone")
    public Result<LoginVo> createUser(HttpServletResponse response, @Valid @RequestBody PhoneLoginDto phoneLoginDto) throws Exception {
        return Result.ok(authService.createUser(response, phoneLoginDto));
    }

    //用户名登录
    @GetMapping("/loginByUsername")
    public Result<LoginVo> login(HttpServletResponse response, @Valid @ModelAttribute LoginDto loginDto){
        return Result.ok(authService.login(response,loginDto));
    }

    //获取手机验证码
    @GetMapping("/code")
    public Result<Void> getPhoneCode(@RequestParam("phone") @NotBlank(message = "手机号不能为空") String phone) throws Exception {
        authService.sendCode(phone);

        return Result.ok(null);
    }

    //修改手机号
    @PatchMapping("/changePhone")
    public Result<Void> changePhone(@Valid @RequestBody ChangePhoneDto changePhoneDto, @RequestHeader(NumConstant.T_ID) Long id) throws Exception {
        authService.changePhone(id, changePhoneDto);

        return Result.ok(null);
    }

    //修改密码
    @PatchMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody ChangePasswordDto changePasswordDto) throws Exception {
        authService.changePassword(changePasswordDto);

        return Result.ok(null);
    }

    //刷新access_token
    @GetMapping("/refresh")
    public Result<LoginVo> refreshAccessToken(HttpServletResponse response,@CookieValue(NumConstant.REF_T_NAME) String refreshToken){
        return Result.ok(authService.refreshAccessToken(response, refreshToken));
    }

    //获取用户信息
    @GetMapping("/info")
    public Result<LoginInfoVo> getLoginInfo(@RequestHeader(NumConstant.T_ID) Long id) throws MinioException {
        return Result.ok(authService.getLoginInfo(id));
    }

    //获取用户头像
    @GetMapping("/avatar")
    public void getAvatar(HttpServletResponse response,@RequestHeader(NumConstant.T_ID) Long userId) throws MinioException, IOException {
        authService.getAvatar(response, userId);
    }

    //修改用户头像
    @PostMapping("/changeAvatar")
    public Result<Void> changeAvatar(@RequestHeader(NumConstant.T_ID) Long id, @NotNull(message = "文件不能为空") @RequestParam(NumConstant.FILE_NAME) MultipartFile file, @NotBlank(message = "uid不能为空") @RequestParam(NumConstant.UID_NAME) String uid) throws Exception {
        authService.changeAvatar(id, file, uid);

        return Result.ok(null);
    }

    //修改用户信息
    @PatchMapping("/changeInfo")
    public Result<Void> changeInfo(@RequestHeader(NumConstant.T_ID) Long id,@Valid @RequestBody ChangeInfoDto changeInfoDto) {
        authService.changeInfo(id, changeInfoDto);

        return Result.ok(null);
    }
}
