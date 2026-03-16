-- 操作日志表
CREATE TABLE IF NOT EXISTS `t_operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '操作用户ID',
  `username` VARCHAR(50) COMMENT '操作用户名',
  `module` VARCHAR(50) COMMENT '操作模块',
  `action` VARCHAR(20) COMMENT '操作类型: CREATE/UPDATE/DELETE',
  `description` VARCHAR(200) COMMENT '操作描述',
  `request_url` VARCHAR(200) COMMENT '请求路径',
  `request_method` VARCHAR(10) COMMENT '请求方法',
  `ip` VARCHAR(50) COMMENT 'IP地址',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  INDEX `idx_user_time` (`user_id`, `create_time`),
  INDEX `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
