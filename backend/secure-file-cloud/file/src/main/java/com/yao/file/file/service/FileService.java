package com.yao.file.file.service;


import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Cache;
import com.yao.file.file.model.dto.*;
import com.yao.file.file.model.entity.FileEntity;
import com.yao.file.file.model.query.UserFileQuery;
import com.yao.file.file.model.vo.*;
import com.yao.file.file.service.category.CategoryService;
import com.yao.file.file.service.downloadNum.DownloadNumService;
import com.yao.file.file.service.userFileDownload.UserFileDownloadService;
import com.yao.file.utils.PageResult;
import com.yao.file.utils.enums.ErrorCode;
import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.error.BaseError;
import com.yao.file.utils.logger.GetLogger;
import io.minio.*;
import io.minio.errors.MinioException;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 文件上传服务类
 */
@Service
public class FileService extends ServiceImpl<FileMapper, FileEntity> implements FileIService {
    private static final Logger B_LOGGER = GetLogger.getBusinessLogger();
    private static final Logger E_LOGGER = GetLogger.getErrorLogger();

    private final StringRedisTemplate stringRedisTemplate;
    private final CategoryService categoryService;
    private final MinioClient minioClient;
    private final FileMapper fileMapper;
    private final CacheManager cacheManager;
    private final Map<Long, Set<String>> userKeyIndex;        //放用户分页本地缓存的key
    private final DownloadNumService downloadNumService;
    private final ExecutorService executorService;
    private final UserFileDownloadService userFileDownloadService;

    @Value("${minio.bucket-name}")
    private String bucketName;

    public FileService(StringRedisTemplate stringRedisTemplate, DownloadNumService downloadNumService,ExecutorService executorService,
                       MinioClient minioClient, CacheManager cacheManager, FileMapper fileMapper, CategoryService categoryService, UserFileDownloadService userFileDownloadService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.minioClient = minioClient;
        this.cacheManager = cacheManager;
        this.userKeyIndex = new ConcurrentHashMap<>();
        this.fileMapper = fileMapper;
        this.categoryService = categoryService;
        this.downloadNumService = downloadNumService;
        this.executorService = executorService;
        this.userFileDownloadService = userFileDownloadService;
    }

    //获取userKeyIndex的set
    private Set<String> getUserKeyIndexSet(Long userId) {
        return userKeyIndex.computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet());  //ConcurrentHashMap.newKeySet()是线程安全的set 无专门的currentHashSet
    }

    //记录key
    private void recordKey(Long userId, String key) {
        getUserKeyIndexSet(userId).add(key);
    }

    //删除某个用户的所有key
    @SuppressWarnings("unchecked")
    private void deleteAllKey(Long userId){
        Set<String> keys = userKeyIndex.remove(userId);

        if (keys == null) return;

        Cache<Object, Object> nativeCache = (Cache<Object, Object>) Objects.requireNonNull(cacheManager.getCache("fileUpload")).getNativeCache();

        nativeCache.invalidateAll(keys);
    }

    //获取用户文件上传数
    public Long getFileCount(Long userId) {
        B_LOGGER.info("开始获取用户文件上传数,userId:{}", userId);

        String key = NumConstant.USER_FILE_COUNT + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseObject(value, Long.class);

        Long count = lambdaQuery().eq(FileEntity::getCreatedById, userId)
                .eq(FileEntity::getStatus,0)
                .count();

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(count));

        return count;
    }

    //获取用户近7日上传量
    @Cacheable(value = "fileUpload", key = "'userWeekUpload:'+#userId")
    public List<DaySumVo> getWeekUpload(Long userId) {
        B_LOGGER.info("开始获取用户近7日上传量,userId:{}", userId);

        String key = NumConstant.USER_WEEK_UPLOAD + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseArray(value, DaySumVo.class);

        List<DaySumVo> daySumVos = fileMapper.getWeekUpload(userId);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(daySumVos), Duration.ofHours(5));

        return daySumVos;
    }

    //获取用户正在上传文件数量
    public Long getUploadingCount(Long userId) {
        B_LOGGER.info("开始获取用户正在上传文件数量,userId:{}", userId);

        String key = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseObject(value, Long.class);

        Long count = lambdaQuery().eq(FileEntity::getCreatedById, userId)
                .eq(FileEntity::getStatus,1)
                .count();

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(count));

        return count;
    }

    //获取用户各类别上传文件大小
    @Cacheable(value = "fileUpload", key = "'userCategorySize:'+#userId")
    public List<CategorySizeVo> getUserCategorySize(Long userId) {
        B_LOGGER.info("开始获取用户各类别上传文件大小,userId:{}", userId);

        String key = NumConstant.USER_CATEGORY_SIZE + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseArray(value, CategorySizeVo.class);

        List<CategorySizeVo> categorySizeVos = fileMapper.getUserCategorySize(userId);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(categorySizeVos), Duration.ofHours(5));

        return categorySizeVos;
    }

    //获取用户文件上传大小
    public Long getFileSize(Long userId) {
        B_LOGGER.info("开始获取用户文件上传大小,userId:{}", userId);

        String key = NumConstant.USER_FILE_SIZE + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseObject(value, Long.class);

        Long size = fileMapper.getTotalSize(userId);

        System.out.println("size: " + size);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(size),Duration.ofHours(5));

        return size;
    }

    //文件经后端中转上传
    public void uploadFile(Long userId, UploadDto uploadDto) throws IOException, MinioException {
        B_LOGGER.info("开始上传文件,userId:{}", userId);

        MultipartFile file = uploadDto.getFile();
        String uid = uploadDto.getUid();
        String hash = uploadDto.getHash();

        long fileSize = file.getSize();
        String contentType = file.getContentType(); // 获取文件类型

        Long categoryId = categoryService.getCategoryByContentType(contentType); // 根据文件类型获取分类

        String filename= file.getOriginalFilename(); // 获取文件名带后缀
        String suffix = StringUtils.getFilenameExtension(filename); // 获取文件后缀

        if(filename==null || suffix==null) throw new BaseError(ErrorCode.FILE_ERROR);

        String filenamePrefix = filename.substring(0,filename.lastIndexOf('.')).toLowerCase(); // 获取文件名前缀
        String objectName= userId.toString()+'/'+filenamePrefix+'/'+uid+'.'+suffix;

        System.out.println("objectName: " + objectName);

        FileEntity fileEntity = FileEntity.builder()
                .categoryId(categoryId)
                .originalName(filename)
                .objectName(objectName)
                .fileSize(fileSize)
                .fileHash(hash)
                .contentType(contentType)
                .createdById(userId)
                .description(uploadDto.getDescription())
                .build();

        try {
            if(!save(fileEntity)) throw new BaseError(ErrorCode.CREATE_ERROR);

            String key = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
            stringRedisTemplate.opsForValue().increment(key,1);

            // 删除用户上传历史缓存
            String keyPattern = NumConstant.USER_FILE_PRE + ':' + userId + ":*";
            scanAndDelete(keyPattern);

            deleteAllKey(userId);
        } catch (DuplicateKeyException e) {
            throw new BaseError(ErrorCode.FILE_EXIST_ERROR);
        }

        //同步上传
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucketName)
                .stream(file.getInputStream(), fileSize, (long) -1)
                .object(objectName)
                .contentType(contentType)
                .build());

        Long id = fileEntity.getId();

        CompletableFuture.runAsync(()->{
            FinishDto finishDto = new FinishDto(id, fileSize);

            updateFileStatus(userId, finishDto);
        },executorService).exceptionally(e -> {
            E_LOGGER.error("更新文件状态异常，文件ID：{}", id, e);

            return null;
        });
    }

    //返回预签名URL(直传不分片时)
    public UrlVo getPresignedUrl(Long userId, ApplyUrlDto applyUrlDto) throws MinioException {
        B_LOGGER.info("开始获取预签名URL,userId:{}", userId);

        String filename = applyUrlDto.getFileName();
        String uid = applyUrlDto.getUid();
        String contentType = applyUrlDto.getContentType();
        Long categoryId = categoryService.getCategoryByContentType(contentType); // 根据文件类型获取分类

        String suffix = StringUtils.getFilenameExtension(filename); // 获取文件后缀

        if(suffix==null) throw new BaseError(ErrorCode.FILE_ERROR);

        String filenamePrefix = filename.substring(0,filename.lastIndexOf('.')).toLowerCase(); // 获取文件名前缀

        String objectName= userId.toString()+'/'+filenamePrefix+'/'+uid+'.'+suffix;

        FileEntity fileEntity = FileEntity.builder()
                .categoryId(categoryId)
                .originalName(filename)
                .objectName(objectName)
                .fileSize(applyUrlDto.getFileSize())
                .fileHash(applyUrlDto.getHash())
                .contentType(contentType)
                .createdById(userId)
                .description(applyUrlDto.getDescription())
                .build();

        try {
            if(!save(fileEntity)) throw new BaseError(ErrorCode.CREATE_ERROR);

            String keyCount = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
            stringRedisTemplate.opsForValue().increment(keyCount,1);

            // 删除用户上传历史缓存
            String key = NumConstant.USER_FILE_PRE + ':' + userId + ":*";
            scanAndDelete(key);

            deleteAllKey(userId);
        } catch (DuplicateKeyException e) {
            throw new BaseError(ErrorCode.FILE_EXIST_ERROR);
        }

        String url= minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Http.Method.PUT)
                .bucket(bucketName)
                .object(objectName)
                .expiry(1, TimeUnit.HOURS)
                .build());

        return UrlVo.builder()
                .url(url)
                .id(fileEntity.getId())
                .build();
    }

    //返回预签名URL(前端查看文件时)
    public String getPresignedUrl(Long id) throws MinioException {
        B_LOGGER.info("开始获取预签名URL,id:{}", id);

        FileEntity fileEntity = lambdaQuery().eq(FileEntity::getId,id).one();

        if(fileEntity==null) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

        if(fileEntity.getStatus()==1) throw new BaseError(ErrorCode.FILE_UPLOADING_ERROR);

        return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Http.Method.GET)
                .bucket(bucketName)
                .object(fileEntity.getObjectName())
                .expiry(30, TimeUnit.MINUTES)
                .extraQueryParams(Map.of(
                        "response-content-disposition","inline" //inline表示浏览器直接打开，attachment表示浏览器下载
                ))
                .build());
    }

    //返回预签名URL(前端下载文件时)
    public String getPresignedUrlForDownload(Long userId,Long id) throws MinioException {
        B_LOGGER.info("开始获取预签名URL ,id:{}", id);

        String key = NumConstant.FILE_DOWNLOAD_TIME + ':' + userId + ':' + id;
        String value = stringRedisTemplate.opsForValue().get(key);

        if(value != null) throw new BaseError(ErrorCode.FILE_TIME_ERROR);

        stringRedisTemplate.opsForValue().set(key, "1", Duration.ofSeconds(30));

        FileEntity fileEntity = lambdaQuery().eq(FileEntity::getId,id).one();

        if(fileEntity==null) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

        if(fileEntity.getStatus()==1) throw new BaseError(ErrorCode.FILE_UPLOADING_ERROR);

        String originalName = fileEntity.getOriginalName();

        String asciiFallback = originalName.replaceAll("[^\\x20-\\x7E]", "_")
                .replace("\"", "").replace("\\", "");

        String encoded = URLEncoder.encode(originalName, StandardCharsets.UTF_8)
                .replace("+", "%20");   // 关键：+ 还原成 %20

        String url= minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                .method(Http.Method.GET)
                .bucket(bucketName)
                .object(fileEntity.getObjectName())
                .expiry(5, TimeUnit.HOURS)
                .extraQueryParams(Map.of(
                        "response-content-disposition", "attachment; filename=\"" + asciiFallback + "\"; filename*=UTF-8''" + encoded    //inline表示浏览器直接打开，attachment表示浏览器下载
                ))
                .build());

        CompletableFuture.runAsync(()-> userFileDownloadService.createFileDownloadRecord(userId,id),executorService).exceptionally(e-> {
            B_LOGGER.error("创建文件下载记录失败", e);
            return null;
        });

        return url;
    }

    //返回预签名url(分片上传时)
    public List<ChunkVo> getPresignedUrls(ChunkUrlDto chunkUrlDto) {
        B_LOGGER.info("开始获取预签名URL");

        int batchChunkNum = chunkUrlDto.getBatchChunkNum();
        int startIndex = chunkUrlDto.getStartIndex();
        String fileHash = chunkUrlDto.getFileHash();

        if(batchChunkNum<=0 || batchChunkNum>10 || startIndex<0) throw new BaseError(ErrorCode.PARAM_ERROR);

        List<Integer> chunkIndexList = new ArrayList<>(); // 分片索引列表

        for (int i = 0; i < batchChunkNum; i++) {
            chunkIndexList.add(startIndex + i);
        }

        return fileMapper.isChunkUploaded(fileHash, chunkIndexList).stream()
                .map(item->{
                    if(item.getIsUploaded()==1) return ChunkVo.builder()
                            .chunkIndex(-1)
                            .url("")
                            .build();

                    Integer chunkIndex = item.getChunkIndex();
                    String objectName=fileHash+'/'+chunkIndex.toString();
                    String url;

                    try {
                        url= minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                                .method(Http.Method.PUT)
                                .bucket(bucketName)
                                .object(objectName)
                                .expiry(30, TimeUnit.MINUTES)
                                .build());
                    } catch (MinioException e) {
                        throw new RuntimeException(e);
                    }

                    return ChunkVo.builder()
                            .chunkIndex(chunkIndex)
                            .url(url)
                            .build();
                })
                .toList();
    }

    //记录已上传完分片
    public void recordChunk(ChunkUploadDto chunkUploadDto){
        B_LOGGER.info("开始记录已上传完分片");

        String fileHash = chunkUploadDto.getFileHash();
        Integer chunkIndex = chunkUploadDto.getChunkIndex();
        String objectName=fileHash+'/'+chunkIndex.toString();

        try{
            if(!fileMapper.recordChunk(fileHash, chunkIndex, objectName)) throw new BaseError(ErrorCode.CREATE_ERROR);
        } catch(DuplicateKeyException e){
            throw new BaseError(ErrorCode.CHUNK_EXIST_ERROR);
        }
    }

    //合并分片
    public void mergeChunk(Long userId,MergeChunkDto mergeChunkDto) throws MinioException {
        B_LOGGER.info("开始合并分片");

        String fileHash = mergeChunkDto.getFileHash();
        String fileName = mergeChunkDto.getFileName();
        String uid = mergeChunkDto.getUid();
        Long id = mergeChunkDto.getId();
        Long fileSize = mergeChunkDto.getFileSize();
        int chunkNum = mergeChunkDto.getChunkNum();

        List<MergeChunkVo> mergeChunkVoList = fileMapper.getMergeChunk(fileHash);

        if(mergeChunkVoList==null || mergeChunkVoList.isEmpty()) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

        mergeChunkVoList.sort(Comparator.comparingInt(MergeChunkVo::getChunkIndex));

        int startIndex = mergeChunkVoList.getFirst().getChunkIndex();
        int endIndex= mergeChunkVoList.getLast().getChunkIndex();
        int size=mergeChunkVoList.size();

        if(size!=chunkNum || startIndex!=0 || endIndex!=chunkNum-1) throw new BaseError(ErrorCode.CHUNK_NOT_COMPLETE_ERROR);

        List<SourceObject> sourceObjectList = mergeChunkVoList.stream().map(item->{
            String objectName = item.getObjectName();

            return SourceObject.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build();
        }).collect(Collectors.toCollection(ArrayList::new));

        String suffix = StringUtils.getFilenameExtension(fileName); // 获取文件后缀

        if(suffix==null) throw new BaseError(ErrorCode.FILE_ERROR);

        String filenamePrefix = fileName.substring(0,fileName.lastIndexOf('.')).toLowerCase(); // 获取文件名前缀

        String finalObjectName= userId.toString()+'/'+filenamePrefix+'/'+uid+'.'+suffix;

        minioClient.composeObject(ComposeObjectArgs.builder()
                .bucket(bucketName)
                .object(finalObjectName)
                .sources(sourceObjectList)
                .build());

        CompletableFuture.runAsync(()->{
            //更新文件状态
            FinishDto finishDto = new FinishDto(id, fileSize);

            updateFileStatus(userId, finishDto);
        },executorService).exceptionally(e -> {
            E_LOGGER.error("更新文件状态异常，文件ID：{}", id, e);

            return null;
        });
    }

    //记录文件上传
    public Long recordFileUpload(Long userId, UploadRecordDto uploadRecordDto) {
        B_LOGGER.info("开始记录文件上传,userId:{}", userId);

        String filename = uploadRecordDto.getFileName();
        String uid = uploadRecordDto.getUid();
        String contentType = uploadRecordDto.getContentType();
        Long categoryId = categoryService.getCategoryByContentType(contentType); // 根据文件类型获取分类

        String suffix = StringUtils.getFilenameExtension(filename); // 获取文件后缀

        if(suffix==null) throw new BaseError(ErrorCode.FILE_ERROR);

        String filenamePrefix = filename.substring(0,filename.lastIndexOf('.')).toLowerCase(); // 获取文件名前缀

        String objectName= userId.toString()+'/'+filenamePrefix+'/'+uid+'.'+suffix;

        FileEntity fileEntity = FileEntity.builder()
                .categoryId(categoryId)
                .originalName(filename)
                .objectName(objectName)
                .fileSize(uploadRecordDto.getFileSize())
                .fileHash(uploadRecordDto.getHash())
                .contentType(contentType)
                .createdById(userId)
                .description(uploadRecordDto.getDescription())
                .build();

        try {
            if(!save(fileEntity)) throw new BaseError(ErrorCode.CREATE_ERROR);

            String keyCount = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
            stringRedisTemplate.opsForValue().increment(keyCount,1);

            // 删除用户上传历史缓存
            String key = NumConstant.USER_FILE_PRE + ':' + userId + ":*";
            scanAndDelete(key);

            deleteAllKey(userId);
        } catch (DuplicateKeyException e) {
            throw new BaseError(ErrorCode.FILE_EXIST_ERROR);
        }

        return fileEntity.getId();
    }

    //返回用户上传历史
    @Cacheable(value = "fileUpload", key = "'userFile:'+#userId+':'+#userFileQuery.page+':'+#userFileQuery.size",
              condition = "#userFileQuery.page<=3")
    public PageResult<UploadVo> getUploadHistory(Long userId, UserFileQuery userFileQuery) {
        B_LOGGER.info("开始获取用户上传历史,userId:{}", userId);

        int page= userFileQuery.getPage();
        int size= userFileQuery.getSize();

        if(page<=3) {
            String key = NumConstant.USER_FILE_PRE + ':' + userId + ":" + page + ":" + size;
            recordKey(userId, key);

            String value=stringRedisTemplate.opsForValue().get(key);

            if(value!=null) return JSON.parseObject(value, new TypeReference<PageResult<UploadVo>>() {});

            Page<UploadVo> pageResult = new Page<>(page, size);

            PageResult<UploadVo> result = PageResult.getPageResult(fileMapper.getUploadHistory(pageResult, userId));

            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(result), Duration.ofHours(5));

            return result;
        }

        Page<UploadVo> pageResult = new Page<>(page, size);

        return PageResult.getPageResult(fileMapper.getUploadHistory(pageResult, userId));
    }

    //修改文件状态为上传完
    @Caching(evict = {
            @CacheEvict(value = "fileStatus", key = "'fileStatus:'+#id"),
            @CacheEvict(value = "fileUpload", key = "'userCategorySize:'+#userId"),
            @CacheEvict(value = "fileUpload", key = "'userWeekUpload:'+#userId")
    })
    public void updateFileStatus(Long userId, FinishDto finishDto) {
        Long id = finishDto.getId();

        B_LOGGER.info("开始修改文件状态为上传完,id:{}", id);

        boolean result=lambdaUpdate().eq(FileEntity::getId,id).set(FileEntity::getStatus, 0).update();

        if(!result) throw new BaseError(ErrorCode.UPDATE_ERROR);

        // 删除缓存
        //删caffeine缓存
        Objects.requireNonNull(cacheManager.getCache("fileStatus")).evict("fileStatus:"+id);
        Objects.requireNonNull(cacheManager.getCache("fileUpload")).evict("userCategorySize:"+userId);
        Objects.requireNonNull(cacheManager.getCache("fileUpload")).evict("userWeekUpload:"+userId);

        String keyNum = NumConstant.USER_FILE_COUNT + ':' + userId;
        stringRedisTemplate.opsForValue().increment(keyNum, 1);

        String keySize = NumConstant.USER_FILE_SIZE + ':' + userId;
        stringRedisTemplate.delete(keySize);

        String keyCount = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
        stringRedisTemplate.opsForValue().decrement(keyCount, 1);

        String keyWeek = NumConstant.USER_WEEK_UPLOAD + ':' + userId;
        stringRedisTemplate.delete(keyWeek);

        String keyCate = NumConstant.USER_CATEGORY_SIZE + ':' + userId;
        stringRedisTemplate.delete(keyCate);

        String key= NumConstant.FILE_STATUS_PRE + ':' + id;
        stringRedisTemplate.delete(key);

        CompletableFuture.runAsync(()-> downloadNumService.initDownloadNum(id),executorService).exceptionally(e -> {
            E_LOGGER.error("更新文件状态异常，文件ID：{}", id, e);

            return null;
        });
    }

    //查询文件状态
    @Cacheable(value = "fileStatus", key = "'fileStatus:'+#id")
    public Integer getFileStatus(Long id) {
        B_LOGGER.info("开始查询文件状态,id:{}", id);

        String key= NumConstant.FILE_STATUS_PRE + ':' + id;

        String value=stringRedisTemplate.opsForValue().get(key);

        if(value!=null) return JSON.parseObject(value, Integer.class);

        Integer status=lambdaQuery().select(FileEntity::getStatus).eq(FileEntity::getId,id).one().getStatus();

        if(status==null) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(status), Duration.ofHours(5));

        return status;
    }

    //批量查询文件状态
    public Map<Long, Integer> getFileStatus(List<Long> ids) {
        if(ids.isEmpty()||ids.size() > 20) throw new BaseError(ErrorCode.PARAM_ERROR);

        B_LOGGER.info("开始批量查询文件状态,ids:{}", ids);

        Map<Long, Integer> result = lambdaQuery().in(FileEntity::getId, ids)
                .list().stream()
                .collect(Collectors.toMap(FileEntity::getId, FileEntity::getStatus));

        ids.forEach(id-> result.putIfAbsent(id, null));

        return result;
    }

    //删除上传中的文件
    public void deleteUploadingFile(Long userId, DeleteUploading deleteUploading) {
        Long id = deleteUploading.getFileId();

        B_LOGGER.info("开始删除上传中的文件,userId:{},id:{}", userId, id);

        boolean result=lambdaUpdate().eq(FileEntity::getId,id)
                .eq(FileEntity::getCreatedById, userId)
                .eq(FileEntity::getStatus, 1)
                .set(FileEntity::getDeleted, 0)
                .update();

        if(!result) {
            FileEntity fileEntity = lambdaQuery().eq(FileEntity::getId, id).one();

            if(fileEntity == null) throw new BaseError(ErrorCode.FILE_NOT_EXIST_ERROR);

            if(fileEntity.getStatus() != 1) throw new BaseError(ErrorCode.FILE_NOT_UPLOADING_ERROR);
        }

        String keyCount = NumConstant.USER_UPLOADING_COUNT + ':' + userId;
        stringRedisTemplate.opsForValue().decrement(keyCount, 1);

        // 删除用户上传历史缓存
        String key = NumConstant.USER_FILE_PRE + ':' + userId + ":*";
        scanAndDelete(key);

        deleteAllKey(userId);
    }

    private void scanAndDelete(String key) {
        ScanOptions options = ScanOptions.scanOptions().match(key)
                .count(100)
                .build();

        List<String> keys = new ArrayList<>();

        try (Cursor<String> cursor = stringRedisTemplate.scan(options)) {
            cursor.forEachRemaining(keys::add);
        }

        if(!keys.isEmpty()) {
            stringRedisTemplate.delete(keys);
        }
    }
}