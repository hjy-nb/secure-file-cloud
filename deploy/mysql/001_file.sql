create database file;

use file;

CREATE TABLE `f_auth` (
    `id`            BIGINT       NOT NULL COMMENT '主键（雪花ID）',
    `username`      VARCHAR(64)  NOT NULL COMMENT '登录账号',
    `password`      VARCHAR(128) NOT NULL COMMENT '密码（BCrypt 密文）',
    `phone`         VARCHAR(100) NULL COMMENT '登录手机号',
    `nickname`      VARCHAR(64)      DEFAULT NULL COMMENT '昵称',
    `avatar`        VARCHAR(255)     DEFAULT NULL COMMENT '存头像的对象名，minio中',
    `content_type`  varchar(64)      default null COMMENT '头像文件格式',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
	`updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户登录凭证表';

CREATE TABLE `f_file_type` (
  `id`            BIGINT          NOT NULL COMMENT '主键ID',
  `type_name`     VARCHAR(100) NOT NULL COMMENT '类型名称(如 JPG图片、PDF文档)',
  `category`      VARCHAR(50)  NOT NULL COMMENT '大类（MIME前缀)',
  `status`        TINYINT      DEFAULT 1 COMMENT '状态:1-启用 0-停用',
  `deleted`        TINYINT      DEFAULT 1 COMMENT '状态:1-正常 0-已删除(逻辑删)',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件类型表';

INSERT INTO `f_file_type` (`id`, `type_name`, `category`, `status`) VALUES
(1842013928475013121, '图片', 'image',       1),
(1842013928475013122, '音频', 'audio',       1),
(1842013928475013123, '视频', 'video',       1),
(1842013928475013124, '文本', 'text',        1),
(1842013928475013125, '文档', 'application', 1),
(1842013928475013126, '其他', 'other',       1);

CREATE TABLE `f_file` (
  `id`            BIGINT       NOT NULL COMMENT '主键ID',
  `category_id`   BIGINT       NOT NULL COMMENT '类别id',
  `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名(含后缀)',
  `object_name`   VARCHAR(512) NOT NULL COMMENT 'MinIO对象名(如 2026/11/22/uuid.jpg)',
  `file_size`     BIGINT       NOT NULL COMMENT '文件大小(字节)',
  `file_hash`     VARCHAR(128) DEFAULT NULL COMMENT '文件哈希(用于秒传/去重)',
  `content_type`  VARCHAR(100) DEFAULT NULL COMMENT 'MIME类型(image/jpeg等)',
  `description`   varchar(512) DEFAULT NULL COMMENT '文件描述',
  `status`        TINYINT      DEFAULT 1 COMMENT '状态:1-上传中 0-正常 ',
  `deleted`        TINYINT      DEFAULT 1 COMMENT '状态:1-正常 0-已删除(逻辑删)',
  `created_by_id` BIGINT       DEFAULT NULL COMMENT '上传人ID',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  `updated_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_object` (`object_name`),
  UNIQUE KEY `f_hash`(`file_hash`),
  KEY `idx_cat_status_time` (`category_id`, `status`, `created_at`),
  KEY `idx_creator` (`created_by_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件元数据表(MinIO)';

CREATE TABLE `f_file_download` (
  `id`          BIGINT      NOT NULL COMMENT '主键ID',
  `file_id`     BIGINT      NOT NULL COMMENT '文件ID(关联 f_file.id)',
  `download_num` INT        NOT NULL DEFAULT 0 COMMENT '下载量',
  `deleted`        TINYINT      DEFAULT 1 COMMENT '状态:1-正常 0-已删除(逻辑删)',
  `updated_at` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_file` (`file_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件下载量分表';

CREATE TABLE `f_file_user` (
  `id`          BIGINT      NOT NULL COMMENT '主键ID',
  `file_id`     BIGINT      NOT NULL COMMENT '文件ID(关联 f_file.id)',
  `user_id`     BIGINT      NOT NULL COMMENT '下载用户ID',
  `deleted`        TINYINT      DEFAULT 1 COMMENT '状态:1-正常 0-已删除(逻辑删)',
  `created_at`  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`, `deleted`),
  KEY `idx_file` (`file_id`, `deleted`),
  KEY `idx_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件下载表';

CREATE TABLE `f_file_chunk` (
  `id`          BIGINT AUTO_INCREMENT PRIMARY KEY,
  `file_hash`   VARCHAR(128)  NOT NULL COMMENT '完整文件的hash',
  `chunk_index` INT           NOT NULL COMMENT '分片索引',
  `object_name` VARCHAR(512)  NOT NULL COMMENT 'MinIO分片临时对象名',
  `uploaded`    TINYINT       DEFAULT 1 COMMENT '是否已上传:1-是 0-否',
  `deleted`     TINYINT       DEFAULT 1 COMMENT '状态:1-正常 0-已删除(逻辑删)',
  `created_at`  DATETIME      DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_hash_index` (`file_hash`, `chunk_index`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件分片表';