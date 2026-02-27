-- 商品降价订阅表
DROP TABLE IF EXISTS `litemall_price_subscription`;
CREATE TABLE `litemall_price_subscription` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `goods_id` int(11) NOT NULL COMMENT '商品ID',
  `subscribe_price` decimal(10,2) DEFAULT NULL COMMENT '订阅时的商品价格',
  `status` tinyint(1) DEFAULT '1' COMMENT '订阅状态：1-有效，0-已取消',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`),
  KEY `idx_goods_id` (`goods_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品降价订阅表';

-- 商品降价通知表（站内信）
DROP TABLE IF EXISTS `litemall_price_notice`;
CREATE TABLE `litemall_price_notice` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `goods_id` int(11) NOT NULL COMMENT '商品ID',
  `goods_name` varchar(127) DEFAULT NULL COMMENT '商品名称',
  `old_price` decimal(10,2) DEFAULT NULL COMMENT '降价前价格',
  `new_price` decimal(10,2) DEFAULT NULL COMMENT '降价后价格',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间，如果是NULL则是未读状态',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品降价通知表';