-- 商品降价订阅功能相关表结构

--
-- Table structure for table `litemall_goods_subscribe`
--

DROP TABLE IF EXISTS `litemall_goods_subscribe`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `litemall_goods_subscribe` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL DEFAULT '0' COMMENT '用户表的用户ID',
  `goods_id` int(11) NOT NULL DEFAULT '0' COMMENT '商品表的商品ID',
  `goods_name` varchar(127) NOT NULL DEFAULT '' COMMENT '商品名称',
  `pic_url` varchar(255) DEFAULT NULL COMMENT '商品图片',
  `retail_price` decimal(10,2) DEFAULT '0.00' COMMENT '订阅时的商品价格',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品降价订阅表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `litemall_notice_user`
--

DROP TABLE IF EXISTS `litemall_notice_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `litemall_notice_user` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `notice_id` int(11) DEFAULT NULL COMMENT '通知ID',
  `notice_title` varchar(63) DEFAULT NULL COMMENT '通知标题',
  `notice_content` varchar(511) DEFAULT NULL COMMENT '通知内容',
  `user_id` int(11) DEFAULT NULL COMMENT '接收通知的用户ID',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间，如果是NULL则是未读状态',
  `notice_type` tinyint(3) NOT NULL DEFAULT '0' COMMENT '通知类型：0-系统通知，1-降价通知',
  `add_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `deleted` tinyint(1) DEFAULT '0' COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `notice_id` (`notice_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知用户表';
/*!40101 SET character_set_client = @saved_cs_client */;
