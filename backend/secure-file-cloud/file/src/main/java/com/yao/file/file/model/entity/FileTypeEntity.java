package com.yao.file.file.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件类别表
 */
@TableName("f_file_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileTypeEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键（雪花ID）

    @TableField(value = "type_name")
    private String typeName; // 类型名称(如 JPG图片、PDF文档)

    @TableField(value = "category")
    private String category; // 大类（MIME前缀）

    @TableField(value = "status")
    private Integer status; // 状态:1-启用 0-停用

    @TableLogic(value = "1", delval = "0")
    @TableField(value = "deleted")
    private Integer deleted; // 逻辑删除:1-正常 0-已删除

    @TableField(value = "created_at")
    private LocalDateTime createdAt; // 创建时间

    @TableField(value = "updated_at")
    private LocalDateTime updatedAt; // 更新时间
}