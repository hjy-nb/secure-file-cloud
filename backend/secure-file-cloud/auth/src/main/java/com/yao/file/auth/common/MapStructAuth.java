package com.yao.file.auth.common;


import com.yao.file.auth.model.LoginEntity;
import com.yao.file.auth.model.dto.LoginDto;
import com.yao.file.auth.model.vo.LoginInfoVo;
import org.mapstruct.Mapper;

/**
 * MapStruct映射，自动类型转换
 */
@Mapper(componentModel = "spring")
public interface MapStructAuth {
    LoginEntity toEntity(LoginInfoVo loginInfoVo);

    LoginInfoVo toVo(LoginEntity loginEntity);
}
