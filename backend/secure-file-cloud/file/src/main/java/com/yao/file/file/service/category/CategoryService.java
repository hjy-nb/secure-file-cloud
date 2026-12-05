package com.yao.file.file.service.category;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.yao.file.file.common.MapStructAuth;
import com.yao.file.file.model.entity.FileTypeEntity;
import com.yao.file.file.model.vo.CategoryVo;
import com.yao.file.utils.enums.NumConstant;
import com.yao.file.utils.logger.GetLogger;
import org.slf4j.Logger;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;


/**
 * 文件分类服务类
 */

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, FileTypeEntity> implements CategoryIService {
    private static final Logger B_LOGGER= GetLogger.getBusinessLogger();

    private final StringRedisTemplate stringRedisTemplate;
    private final CategoryMapper categoryMapper;
    private final MapStructAuth mapStructAuth;

    public CategoryService(StringRedisTemplate stringRedisTemplate, CategoryMapper categoryMapper, MapStructAuth mapStructAuth) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.categoryMapper = categoryMapper;
        this.mapStructAuth = mapStructAuth;
    }

    //查询所有文件分类
    @Cacheable(value = "categoryCache", key = "'getAllCategory'")
    public List<CategoryVo> getAllCategory() {
        B_LOGGER.info("开始查询所有文件分类");

        String key= NumConstant.FILE_TYPE_CACHE_KEY;

        String value=stringRedisTemplate.opsForValue().get(key);

        if(value!=null) return JSON.parseArray(value,CategoryVo.class);

        List<CategoryVo> categoryVoList = mapStructAuth.toCategoryVoList(lambdaQuery()
                .eq(FileTypeEntity::getStatus,1).list());

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(categoryVoList), Duration.ofHours(5));

        return categoryVoList;
    }

    //根据文件contentType查询分类
    public Long getCategoryByContentType(String contentType){
        B_LOGGER.info("开始根据文件contentType查询分类,contentType:{}", contentType);

        String pre=contentType.substring(0,contentType.indexOf("/"));

        System.out.println(pre);

        String key= NumConstant.FILE_TYPE_KEY+pre;
        String value=stringRedisTemplate.opsForValue().get(key);

        if(value!=null) return JSON.parseObject(value, Long.class);

        Long id=categoryMapper.getCategoryByContentType(pre);

        stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(id), Duration.ofHours(5));

        return id;
    }

}
