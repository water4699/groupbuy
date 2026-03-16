-- 站内消息表
CREATE TABLE IF NOT EXISTS `t_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
  `content` TEXT COMMENT '消息内容',
  `type` VARCHAR(20) NOT NULL DEFAULT 'SYSTEM' COMMENT '消息类型: ORDER/SYSTEM/ACTIVITY',
  `read_status` INT NOT NULL DEFAULT 0 COMMENT '已读状态: 0-未读 1-已读',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `deleted` INT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  INDEX `idx_user_read` (`user_id`, `read_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内消息表';

-- 插入示例消息
INSERT INTO `t_message` (`user_id`, `title`, `content`, `type`, `read_status`) VALUES
(1, '欢迎使用社区团购系统', '您好，欢迎注册成为社区团购系统的用户！您可以浏览商品、参与团购活动、管理订单等。', 'SYSTEM', 0),
(1, '系统维护通知', '系统将于今晚22:00-23:00进行维护升级，届时服务可能短暂中断，请提前做好准备。', 'SYSTEM', 0),
(2, '订单支付成功', '您的订单 GB20260316001 已支付成功，商品将尽快配送，请耐心等候。', 'ORDER', 0),
(2, '新活动通知', '「阳光花园社区」发起了新的团购活动：春季水果大促销，点击查看详情。', 'ACTIVITY', 0),
(3, '订单已发货', '您的订单 GB20260316002 已发出，预计明天送达，请注意查收。', 'ORDER', 0),
(3, '团长审核通过', '恭喜！您的团长申请已通过审核，现在可以创建团购活动了。', 'SYSTEM', 1);
