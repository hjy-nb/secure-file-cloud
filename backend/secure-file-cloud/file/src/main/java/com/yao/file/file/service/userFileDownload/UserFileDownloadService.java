package com.yao.file.file.service.userFileDownload;


import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.ZeroTermsQuery;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.github.benmanes.caffeine.cache.Cache;
import com.yao.file.file.common.MapStructAuth;
import com.yao.file.file.model.entity.EsFileEntity;
import com.yao.file.file.model.entity.FileUserEntity;
import com.yao.file.file.model.query.FileEsQuery;
import com.yao.file.file.model.query.UserFileQuery;
import com.yao.file.file.model.vo.CategorySizeVo;
import com.yao.file.file.model.vo.DaySumVo;
import com.yao.file.file.model.vo.DownloadVo;
import com.yao.file.file.model.vo.EsFileVo;
import com.yao.file.file.service.downloadNum.DownloadNumService;
import com.yao.file.utils.PageResult;
import com.yao.file.utils.enums.ErrorCode;
import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.error.BaseError;
import com.yao.file.utils.logger.GetLogger;
import org.slf4j.Logger;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件下载服务类
 */
//验证码还缺redis，注册时判断验证码也要redis
@Service
public class UserFileDownloadService extends ServiceImpl<UserFileDownloadMapper, FileUserEntity> implements UserFileDownloadIService {
    private static final Logger B_LOGGER = GetLogger.getBusinessLogger();

    private final StringRedisTemplate stringRedisTemplate;
    private final ElasticsearchOperations elasticsearchOperations;
    private final MapStructAuth mapStructAuth;
    private final CacheManager cacheManager;
    private final Map<Long, Set<String>> userKeyIndex;        //放用户分页本地缓存的key
    private final UserFileDownloadMapper userFileDownloadMapper;
    private final DownloadNumService downloadNumService;


    public UserFileDownloadService(StringRedisTemplate stringRedisTemplate, MapStructAuth mapStructAuth,DownloadNumService downloadNumService,
                                   ElasticsearchOperations elasticsearchOperations, CacheManager cacheManager, UserFileDownloadMapper userFileDownloadMapper) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.downloadNumService = downloadNumService;
        this.mapStructAuth = mapStructAuth;
        this.elasticsearchOperations = elasticsearchOperations;
        this.cacheManager = cacheManager;
        this.userKeyIndex = new ConcurrentHashMap<>();
        this.userFileDownloadMapper = userFileDownloadMapper;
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
    private void deleteAllKey(Long userId) {
        Set<String> keys = userKeyIndex.remove(userId);

        if (keys == null) return;

        Cache<Object, Object> nativeCache = (Cache<Object, Object>) Objects.requireNonNull(cacheManager.getCache("fileDownload")).getNativeCache();

        nativeCache.invalidateAll(keys);
    }

    //创建用户文件下载记录
    @Caching(evict = {
            @CacheEvict(value = "fileDownloadCount", key = "#userId"),
            @CacheEvict(value = "fileDownload", key = "'userWeekDownload:'+#userId"),
            @CacheEvict(value = "fileDownload", key = "'userDownloadSize:'+#userId"),
            @CacheEvict(value = "fileDownload", key = "'userCategorySize:'+#userId")
    })
    public void createFileDownloadRecord(Long userId, Long fileId) {
        B_LOGGER.info("创建用户文件下载记录 userId:{}, fileId:{}", userId, fileId);

        FileUserEntity fileUserEntity = FileUserEntity.builder()
                .fileId(fileId)
                .userId(userId)
                .build();

        if (!save(fileUserEntity)) throw new BaseError(ErrorCode.CREATE_ERROR);

        downloadNumService.updateFileDownloadCount(fileId);

        String keyCount = NumConstant.FILE_DOWNLOAD_COUNT_PRE + userId;
        stringRedisTemplate.delete(keyCount);

        String keyWeek = NumConstant.USER_WEEK_DOWNLOAD + ':' + userId;
        stringRedisTemplate.delete(keyWeek);

        String keySize = NumConstant.USER_DOWNLOAD_SIZE + ':' + userId;
        stringRedisTemplate.delete(keySize);

        String keyCategory = NumConstant.USER_CATEGORY_DOWNLOAD_SIZE + ':' + userId;
        stringRedisTemplate.delete(keyCategory);

        // 删除用户上传历史缓存
        String key = "fileDownload" + ':' + userId + ":*";
        scanAndDelete(key);

        deleteAllKey(userId);
    }

    //下载文件总数
    @Cacheable(value = "fileDownloadCount", key = "#userId")
    public Long getFileDownloadCount(Long userId) {
        B_LOGGER.info("获取用户下载文件总数 userId:{}", userId);

        String key = NumConstant.FILE_DOWNLOAD_COUNT_PRE + userId;

        String value = stringRedisTemplate.opsForValue().get(key);

        if (value != null) return JSON.parseObject(value, Long.class);

        long count = lambdaQuery().eq(FileUserEntity::getUserId, userId)
                .count();

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(count), Duration.ofHours(5));

        return count;
    }

    //获取用户下载文件总大小
    @Cacheable(value = "fileDownload", key = "'userDownloadSize:'+#userId")
    public Long getUserDownloadSize(Long userId) {
        B_LOGGER.info("获取用户下载文件总大小 userId:{}", userId);

        String key = NumConstant.USER_DOWNLOAD_SIZE + ':' + userId;

        String value = stringRedisTemplate.opsForValue().get(key);

        if (value != null) return JSON.parseObject(value, Long.class);

        Long size=userFileDownloadMapper.getUserDownloadSize(userId);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(size), Duration.ofHours(5));

        return size;
    }

    //获取用户各类别下载文件大小
    @Cacheable(value = "fileDownload", key = "'userCategorySize:'+#userId")
    public List<CategorySizeVo> getUserCategorySize(Long userId) {
        B_LOGGER.info("开始获取用户各类别上传文件大小,userId:{}", userId);

        String key = NumConstant.USER_CATEGORY_DOWNLOAD_SIZE + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseArray(value, CategorySizeVo.class);

        List<CategorySizeVo> categorySizeVos = userFileDownloadMapper.getUserCategorySize(userId);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(categorySizeVos), Duration.ofHours(5));

        return categorySizeVos;
    }

    //获取用户近7日下载量
    @Cacheable(value = "fileDownload", key = "'userWeekDownload:'+#userId")
    public List<DaySumVo> getWeekDownload(Long userId) {
        B_LOGGER.info("开始获取用户近7日下载量,userId:{}", userId);

        String key = NumConstant.USER_WEEK_DOWNLOAD + ':' + userId;
        String value= stringRedisTemplate.opsForValue().get(key);

        if(value != null) return JSON.parseArray(value, DaySumVo.class);

        List<DaySumVo> daySumVos = userFileDownloadMapper.getWeekDownload(userId);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(daySumVos), Duration.ofHours(5));

        return daySumVos;
    }

    //文件搜索
    public PageResult<EsFileVo> search(FileEsQuery fileEsQuery) {
        B_LOGGER.info("课程教师搜索");

        String input = fileEsQuery.getInput();
        int page = fileEsQuery.getPage();
        int size = fileEsQuery.getSize();
        String type = fileEsQuery.getType();
        int sort = fileEsQuery.getSort();

        BoolQuery.Builder bool = new BoolQuery.Builder();
        Sort sortBy;

        if (StringUtils.hasText(type)) {
            bool.filter(f -> f.term(t -> t.field("typeName").value(type)));
        }

        sortBy = switch (sort) {
            case 1 -> Sort.by(Sort.Direction.DESC, "createdAt");
            case 2 -> Sort.by(Sort.Direction.DESC, "downloadNum");
            case 3 -> Sort.by(Sort.Direction.DESC, "fileSize");
            case -1 -> Sort.by(Sort.Direction.ASC, "createdAt");
            case -2 -> Sort.by(Sort.Direction.ASC, "downloadNum");
            case -3 -> Sort.by(Sort.Direction.ASC, "fileSize");
            default -> throw new BaseError(ErrorCode.PARAM_ERROR);
        };

        if (StringUtils.hasText(input)) {
            bool.must(m -> m.multiMatch(mm -> mm
                    .fields("originalName", "description")
                    .query(input)
                    .fuzziness("AUTO")           //模糊查询，对于错别字也有一定容错
                    .zeroTermsQuery(ZeroTermsQuery.None)  //这是默认，当用户输入全为停用词时，不返回任何结果
            ));
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.bool(bool.build()))
                .withPageable(PageRequest.of(page - 1, size, sortBy))   //从0开始
                .build();

        B_LOGGER.info("课程教师搜索查询条件完成");

        SearchHits<EsFileEntity> searchHits = elasticsearchOperations.search(query, EsFileEntity.class);

        long total = searchHits.getTotalHits();

        long pages = (total + size - 1) / size;

        List<EsFileVo> esFileVos = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(mapStructAuth::toEsFileVo)
                .toList();

        B_LOGGER.info("文件搜索查询结果完成");

        return PageResult.getPageResult(page, pages, size, total, esFileVos);
    }

    //查询用户文件下载记录
    @Cacheable(value = "fileDownload", key = "'fileDownload:'+#userId+':'+#userFileQuery.page+':'+#userFileQuery.size",
            condition = "#userFileQuery.page<=3")
    public PageResult<DownloadVo> getFileDownloadRecord(Long userId, UserFileQuery userFileQuery) {
        B_LOGGER.info("查询用户文件下载记录 userId:{}", userId);

        int page = userFileQuery.getPage();
        int size = userFileQuery.getSize();

        if (page <= 3) {
            String key = "fileDownload" + ':' + userId + ":" + page + ":" + size;
            recordKey(userId, key);

            String value = stringRedisTemplate.opsForValue().get(key);

            if (value != null) return JSON.parseObject(value, new TypeReference<PageResult<DownloadVo>>() {});

            Page<DownloadVo> pageResult = new Page<>(page, size);

            PageResult<DownloadVo> result = PageResult.getPageResult(userFileDownloadMapper.getDownloadHistory(pageResult, userId));

            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(result), Duration.ofHours(5));

            return result;
        }

        Page<DownloadVo> pageResult = new Page<>(page, size);

        return PageResult.getPageResult(userFileDownloadMapper.getDownloadHistory(pageResult, userId));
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