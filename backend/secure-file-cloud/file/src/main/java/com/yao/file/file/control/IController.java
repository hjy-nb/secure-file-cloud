package com.yao.file.file.control;


import com.yao.file.file.model.dto.*;
import com.yao.file.file.model.query.FileEsQuery;
import com.yao.file.file.model.query.UserFileQuery;
import com.yao.file.file.model.vo.*;
import com.yao.file.file.service.FileService;
import com.yao.file.file.service.category.CategoryService;
import com.yao.file.file.service.downloadNum.DownloadNumService;
import com.yao.file.file.service.userFileDownload.UserFileDownloadService;
import com.yao.file.utils.PageResult;
import com.yao.file.utils.Result;
import com.yao.file.utils.enums.NumConstant;
import io.minio.errors.MinioException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

/**
 * 控制器
 */
@RestController
@RequestMapping("/file/file")
@Validated
public class IController {
    private final FileService fileService;
    private final DownloadNumService downloadNumService;
    public final CategoryService categoryService;
    public final UserFileDownloadService userFileDownloadService;

    public IController(FileService fileService, DownloadNumService downloadNumService, CategoryService categoryService, UserFileDownloadService userFileDownloadService) {
        this.fileService = fileService;
        this.downloadNumService = downloadNumService;
        this.categoryService = categoryService;
        this.userFileDownloadService = userFileDownloadService;
    }

    //获取用户文件上传数
    @GetMapping("/countUp")
    public Result<Long> getFileCount(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(fileService.getFileCount(userId));
    }

    //获取用户近7日上传量
    @GetMapping("/weekCount")
    public Result<List<DaySumVo>> getWeekUpload(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(fileService.getWeekUpload(userId));
    }

    //获取用户正在上传文件数量
    @GetMapping("/uploading")
    public Result<Long> getUploadingCount(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(fileService.getUploadingCount(userId));
    }

    //获取用户各类别上传文件大小
    @GetMapping("/categorySize")
    public Result<List<CategorySizeVo>> getUserCategorySize(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(fileService.getUserCategorySize(userId));
    }

    //获取用户文件上传大小
    @GetMapping("/size")
    public Result<Long> getFileSize(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(fileService.getFileSize(userId));
    }

    //文件经后端中转上传
    @PostMapping("/upload")  //表单格式也用ModelAttribute
    public Result<Void> upload(@RequestHeader(NumConstant.T_ID) Long userId,@Valid @ModelAttribute UploadDto uploadDto) throws MinioException, IOException {
        fileService.uploadFile(userId, uploadDto);

        return Result.ok(null);
    }

    //返回预签名URL(直传不分片时)
    @GetMapping("/preSignUrl")
    public Result<UrlVo> getPreSignUrl(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @ModelAttribute ApplyUrlDto applyUrlDto) throws MinioException {
        return Result.ok(fileService.getPresignedUrl(userId, applyUrlDto));
    }

    //返回预签名URL(前端查看文件时)
    @GetMapping("/preSignUrlView")
    public Result<String> getPresignedUrl(@RequestParam(NumConstant.FILE_ID) Long id) throws MinioException {
        return Result.ok(fileService.getPresignedUrl(id));
    }

    //返回用户上传历史
    @GetMapping("/history")
    public Result<PageResult<UploadVo>> getUploadHistory(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @ModelAttribute UserFileQuery userFileQuery){
        return Result.ok(fileService.getUploadHistory(userId, userFileQuery));
    }

    //修改文件状态为上传完
    @PatchMapping("/finish")
    public Result<Void> updateFileStatus(@RequestHeader(NumConstant.T_ID) Long userId,@Valid @RequestBody FinishDto finishDto){
        fileService.updateFileStatus(userId, finishDto);

        return Result.ok(null);
    }

    //查询文件状态
    @GetMapping("/status")
    public Result<Integer> getFileStatus(@NotNull(message = "文件ID不能为空") @RequestParam(NumConstant.FILE_ID) Long id){
        return Result.ok(fileService.getFileStatus(id));
    }

    //批量查询文件状态
    @GetMapping("/statusBatch")
    public Result<Map<Long, Integer>> getFileStatusBatch(@NotNull(message = "文件ID列表不能为空") @NotEmpty(message = "文件ID列表不能为空") @RequestParam(NumConstant.FILE_IDS) List<Long> ids){
        return Result.ok(fileService.getFileStatus(ids));
    }

    //查询文件下载量
    @GetMapping("/downloadNum")
    public Result<Integer> getDownloadNum(@RequestParam(NumConstant.FILE_ID_NAME) Long fileId){
        return Result.ok(downloadNumService.getFileDownloadCount(fileId));
    }

    //删除上传中的文件
    @PatchMapping("/deleteUploading")
    public Result<Void> deleteUploadingFile(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @RequestBody DeleteUploading deleteUploading){
        fileService.deleteUploadingFile(userId, deleteUploading);

        return Result.ok(null);
    }

    //返回预签名url(分片上传时)
    @GetMapping("/preSignUrlChunk")
    public Result<List<ChunkVo>> getPresignedUrls(@Valid @ModelAttribute ChunkUrlDto chunkUrlDto) throws MinioException {
        return Result.ok(fileService.getPresignedUrls(chunkUrlDto));
    }

    //记录已上传完分片
    @PostMapping("/finishChunk")
    public Result<Void> finishChunk(@Valid @RequestBody ChunkUploadDto chunkUploadDto){
        fileService.recordChunk(chunkUploadDto);

        return Result.ok(null);
    }

    //合并分片
    @PostMapping("/mergeChunk")
    public Result<Void> mergeChunk(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @RequestBody MergeChunkDto mergeChunkDto) throws MinioException {
        fileService.mergeChunk(userId, mergeChunkDto);

        return Result.ok(null);
    }

    //记录文件上传
    @PostMapping("/recordFileUpload")
    public Result<Long> recordFileUpload(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @RequestBody UploadRecordDto uploadRecordDto){
        return Result.ok(fileService.recordFileUpload(userId, uploadRecordDto));
    }

    //返回预签名URL(前端下载文件时)
    @GetMapping("/preSignUrlDownload")
    public Result<String> getPresignedUrlDownload(@RequestHeader(NumConstant.T_ID) Long userId,@RequestParam(NumConstant.FILE_ID_NAME) Long id) throws MinioException {
        return Result.ok(fileService.getPresignedUrlForDownload(userId, id));
    }

    //下载文件总数
    @GetMapping("/downloadNumTotal")
    public Result<Long> getDownloadNumTotal(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(userFileDownloadService.getFileDownloadCount(userId));
    }

    //文件搜索
    @GetMapping("/search")
    public Result<PageResult<EsFileVo>> search(@Valid @ModelAttribute FileEsQuery fileEsQuery){
        return Result.ok(userFileDownloadService.search(fileEsQuery));
    }

    //查询用户文件下载记录
    @GetMapping("/downloadRecord")
    public Result<PageResult<DownloadVo>> getDownloadRecord(@RequestHeader(NumConstant.T_ID) Long userId, @Valid @ModelAttribute UserFileQuery userFileQuery){
        return Result.ok(userFileDownloadService.getFileDownloadRecord(userId, userFileQuery));
    }

    //获取用户近7日下载量
    @GetMapping("/downloadNumWeek")
    public Result<List<DaySumVo>> getDownloadNumWeek(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(userFileDownloadService.getWeekDownload(userId));
    }

    //查询所有文件分类
    @GetMapping("/category")
    public Result<List<CategoryVo>> getAllCategory(){
        return Result.ok(categoryService.getAllCategory());
    }

    //获取用户各类别下载文件大小
    @GetMapping("/categoryDownloadSize")
    public Result<List<CategorySizeVo>> getCategoryDownloadSize(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(userFileDownloadService.getUserCategorySize(userId));
    }

    //获取用户下载文件总大小
    @GetMapping("/downloadSize")
    public Result<Long> getUserDownloadSize(@RequestHeader(NumConstant.T_ID) Long userId){
        return Result.ok(userFileDownloadService.getUserDownloadSize(userId));
    }
}
