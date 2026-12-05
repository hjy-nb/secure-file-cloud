package com.yao.file.file.service.downloadNum;


import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yao.file.file.model.entity.FileDownloadEntity;
import com.yao.file.utils.enums.ErrorCode;
import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.error.BaseError;
import com.yao.file.utils.logger.GetLogger;
import org.slf4j.Logger;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;


/**
 * 文件下载数量服务类
 */
//验证码还缺redis，注册时判断验证码也要redis
@Service
public class DownloadNumService extends ServiceImpl<DownloadNumMapper, FileDownloadEntity> implements DownloadNumIService {
    private static final Logger B_LOGGER= GetLogger.getBusinessLogger();
    private static final Logger E_LOGGER= GetLogger.getErrorLogger();

    private final StringRedisTemplate stringRedisTemplate;
    private final ExecutorService executorService;


    public DownloadNumService(StringRedisTemplate stringRedisTemplate, ExecutorService executorService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.executorService = executorService;
    }

    //初始化下载数量
    public void initDownloadNum(Long fileId) {
        B_LOGGER.info("开始初始化文件下载数量，文件ID：{}", fileId);

        FileDownloadEntity count = FileDownloadEntity.builder()
                .fileId(fileId)
                .downloadNum(0)
                .build();

        try{
            if(!save(count)) throw new BaseError(ErrorCode.CREATE_ERROR);
        } catch (DuplicateKeyException e){
            throw new BaseError(ErrorCode.FILE_EXIST);
        }
    }

    //获取文件下载数量
    public Integer getFileDownloadCount(Long fileId) {
        B_LOGGER.info("开始获取文件下载数量，文件ID：{}", fileId);

        String key = NumConstant.FILE_COUNT_PRE + fileId;

        String countStr = stringRedisTemplate.opsForValue().get(key);

        if(countStr != null) return JSON.parseObject(countStr, Integer.class);

        FileDownloadEntity count = lambdaQuery().eq(FileDownloadEntity::getFileId, fileId).one();

        if(count == null) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

        Integer countInt = count.getDownloadNum();

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(countInt));

        return countInt;
    }

    //更新文件下载数量
    public void updateFileDownloadCount(Long fileId) {
        B_LOGGER.info("开始更新文件下载数量，文件ID：{}", fileId);

        String key = NumConstant.FILE_COUNT_PRE + fileId;

        stringRedisTemplate.opsForValue().increment(key, 1);

        CompletableFuture.runAsync(()->{
            lambdaUpdate().eq(FileDownloadEntity::getFileId, fileId)
                    .setSql("download_num = download_num + 1")
                    .update();
        },executorService).exceptionally(e -> {
            E_LOGGER.error("更新文件下载数量异常，文件ID：{}", fileId, e);

            return null;
        });
    }

    //删除文件下载数量
    public void deleteFileDownloadCount(Long fileId) {
        B_LOGGER.info("开始删除文件下载数量，文件ID：{}", fileId);

        boolean result = lambdaUpdate().eq(FileDownloadEntity::getFileId, fileId)
                .set(FileDownloadEntity::getDeleted, 0)
                .update();

        if(!result) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);
    }
}
