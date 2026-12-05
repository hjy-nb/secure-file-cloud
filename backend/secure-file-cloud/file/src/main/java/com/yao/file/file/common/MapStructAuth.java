package com.yao.file.file.common;


import com.yao.file.file.model.entity.EsFileEntity;
import com.yao.file.file.model.entity.FileTypeEntity;
import com.yao.file.file.model.vo.CategoryVo;
import com.yao.file.file.model.vo.EsFileVo;
import org.mapstruct.Mapper;

import java.util.List;

/**
 * MapStruct映射，自动类型转换
 */
@Mapper(componentModel = "spring")
public interface MapStructAuth {
    List<CategoryVo> toCategoryVoList(List<FileTypeEntity> fileTypeEntities);

    EsFileVo toEsFileVo(EsFileEntity esFileEntity);
}
