-- 商品降价订阅功能相关表

-- 商品降价订阅表
DROP TABLE IF EXISTS `litemall_price_subscribe`;
CREATE TABLE `litemall_price_subscribe` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL DEFAULT '0' COMMENT '用户表的用户ID',
  `goods_id` int(11) NOT NULL DEFAULT '0' COMMENT '商品表的商品ID',
  `goods_name` varchar(127) NOT NULL DEFAULT '' COMMENT '商品名称（冗余字段，用于展示）',
  `goods_pic_url` varchar(255) DEFAULT NULL COMMENT '商品图片（冗余字段，用于展示）',
  `original_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '订阅时的商品价格',
  `status` tinyint(3) NOT NULL DEFAULT '0' COMMENT '订阅状态：0-有效，1-已取消，2-已通知',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `goods_id` (`goods_id`),
  KEY `user_goods` (`user_id`,`goods_id`),
  KEY `status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品降价订阅表';

-- 用户站内信表
DROP TABLE IF EXISTS `litemall_user_message`;
CREATE TABLE `litemall_user_message` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL DEFAULT '0' COMMENT '用户表的用户ID',
  `title` varchar(127) NOT NULL DEFAULT '' COMMENT '消息标题',
  `content` varchar(1023) NOT NULL DEFAULT '' COMMENT '消息内容',
  `type` tinyint(3) NOT NULL DEFAULT '0' COMMENT '消息类型：0-降价通知，1-系统通知',
  `biz_id` int(11) DEFAULT '0' COMMENT '业务ID（如商品ID）',
  `biz_type` varchar(31) DEFAULT '' COMMENT '业务类型（如goods）',
  `is_read` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否已读：0-未读，1-已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `is_read` (`is_read`),
  KEY `type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户站内信表';
