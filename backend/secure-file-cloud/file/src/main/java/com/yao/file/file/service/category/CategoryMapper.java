package com.yao.file.file.service.category;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yao.file.file.model.entity.FileTypeEntity;
import com.yao.file.file.model.vo.DaySumVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


/**
 * 继承BaseMapper
 */
public interface CategoryMapper extends BaseMapper<FileTypeEntity> {
    //根据文件contentType查询分类
    @Select("""
             select id
             from f_file_type
             where category = #{pre} and status=1 and deleted=1
             union all
             select id
             from f_file_type
             where category = 'other' and status=1 and deleted=1
             limit 1
             """)
    Long getCategoryByContentType(@Param("pre") String pre);
}
