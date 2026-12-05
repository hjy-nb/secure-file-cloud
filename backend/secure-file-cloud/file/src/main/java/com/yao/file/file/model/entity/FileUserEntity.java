package com.yao.file.file.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件用户下载表
 */

@TableName("f_file_user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileUserEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键（雪花ID）

    @TableField(value = "file_id")
    private Long fileId; // 文件ID(关联 f_file.id)

    @TableField(value = "user_id")
    private Long userId; // 下载用户ID

    @TableLogic(value = "1", delval = "0")
    @TableField(value = "deleted")
    private Integer deleted; // 逻辑删除:1-正常 0-已删除

    @TableField(value = "created_at")
    private LocalDateTime createdAt; // 下载时间
}
