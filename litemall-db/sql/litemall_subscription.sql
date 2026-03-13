-- 商品降价订阅表
DROP TABLE IF EXISTS `litemall_goods_subscription`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `litemall_goods_subscription` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `goods_id` int(11) NOT NULL COMMENT '商品ID',
  `goods_name` varchar(127) NOT NULL DEFAULT '' COMMENT '商品名称',
  `original_price` decimal(10,2) NOT NULL COMMENT '订阅时的商品价格',
  `status` tinyint(1) DEFAULT '1' COMMENT '订阅状态：0取消，1订阅中',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_user_goods` (`user_id`,`goods_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品降价订阅表';

-- 用户站内信表（用于接收降价通知）
DROP TABLE IF EXISTS `litemall_user_notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `litemall_user_notice` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `title` varchar(127) NOT NULL DEFAULT '' COMMENT '通知标题',
  `content` varchar(511) NOT NULL DEFAULT '' COMMENT '通知内容',
  `type` tinyint(3) DEFAULT '1' COMMENT '通知类型：1降价通知，2其他',
  `read_status` tinyint(1) DEFAULT '0' COMMENT '阅读状态：0未读，1已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_read_status` (`read_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户站内信表';
