package com.yao.file.file.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件下载量表
 */
@TableName("f_file_download")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FileDownloadEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键（雪花ID）

    @TableField(value = "file_id")
    private Long fileId; // 文件ID(关联 f_file.id)

    @TableField(value = "download_num")
    private Integer downloadNum; // 下载量

    @TableLogic(value= "1",delval="0")
    @TableField(value = "deleted")
    private Integer deleted; // 逻辑删除:1-正常 0-已删除
}