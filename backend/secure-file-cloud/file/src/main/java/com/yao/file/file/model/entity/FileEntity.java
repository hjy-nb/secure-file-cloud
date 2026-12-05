package com.yao.file.file.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件元数据表
 */
@TableName("f_file")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键（自增）

    @TableField(value = "category_id")
    private Long categoryId; // 类别id(关联 f_file_type.id)

    @TableField(value = "original_name")
    private String originalName; // 原始文件名(含后缀)

    @TableField(value = "object_name")
    private String objectName; // MinIO对象名(如 2026/11/22/uuid.jpg)

    @TableField(value = "file_size")
    private Long fileSize; // 文件大小(字节)

    @TableField(value = "file_hash")
    private String fileHash; // 文件hash值

    @TableField(value = "content_type")
    private String contentType; // MIME类型(image/jpeg等)

    @TableField(value = "description")
    private String description; // 文件描述

    @TableField(value = "status")
    private Integer status; // 状态:1-上传中 0-正常

    @TableLogic(value = "1", delval = "0")
    @TableField(value = "deleted")
    private Integer deleted; // 逻辑删除:1-正常 0-已删除

    @TableField(value = "created_by_id")
    private Long createdById; // 上传人ID

    @TableField(value = "created_at")
    private LocalDateTime createdAt; // 上传时间
}