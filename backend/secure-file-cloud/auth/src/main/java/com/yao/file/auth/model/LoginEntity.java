package com.yao.file.auth.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户登录表
 */
@TableName("f_auth")
@Data
@NoArgsConstructor  // 关键：强制生成无参构造，MyBatis-Plus 映射就不走构造函数了
@AllArgsConstructor // 关键：保留全参构造，保证 @Builder 等功能正常
@Builder
public class LoginEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id; // 主键（雪花ID）

    @TableField(value = "username")
    private String username; // 登录账号

    @TableField(value = "password")
    private String password; // 密码（BCrypt 密文）

    @TableField(value = "phone")
    private String phone; // 登录手机号

    @TableField(value = "nickname")
    private String nickname; // 昵称

    @TableField(value = "avatar")
    private String avatar; // 头像URL

    @TableField(value = "content_type")
    private String contentType; // 头像内容类型

    @TableField(value = "created_at")
    private LocalDateTime createdAt; // 创建时间

    @TableField(value = "updated_at")
    private LocalDateTime updatedAt; // 更新时间
}
