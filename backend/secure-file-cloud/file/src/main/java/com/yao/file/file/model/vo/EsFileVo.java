package com.yao.file.file.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * es返回文件信息
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EsFileVo {
    private String id;  //映射元数据中_id
    private String typeName;
    private Long fileSize;
    private String fileHash;
    private String nickname;
    private Integer downloadNum;
    private Date createdAt;
    private String originalName;
    private String description;
}
