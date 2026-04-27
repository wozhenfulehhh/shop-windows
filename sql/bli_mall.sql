-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: bli_mall
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `carousel`
--

DROP TABLE IF EXISTS `carousel`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carousel` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `cover` varchar(255) DEFAULT NULL COMMENT '封面',
  `goods_id` int DEFAULT NULL COMMENT '商品ID',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carousel`
--

LOCK TABLES `carousel` WRITE;
/*!40000 ALTER TABLE `carousel` DISABLE KEYS */;
INSERT INTO `carousel` VALUES (1,'可口可乐汽水','http://localhost:9999/file/download/Snipaste_2026-04-15_09-39-31.png',3),(2,'苹果17','http://localhost:9999/file/download/苹果17.png',4);
/*!40000 ALTER TABLE `carousel` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cart`
--

DROP TABLE IF EXISTS `cart`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int NOT NULL COMMENT '所属用户ID',
  `goods_id` int NOT NULL COMMENT '商品ID',
  `num` int DEFAULT '1' COMMENT '加入购物车的数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车信息表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart`
--

LOCK TABLES `cart` WRITE;
/*!40000 ALTER TABLE `cart` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `collect`
--

DROP TABLE IF EXISTS `collect`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `collect` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` int DEFAULT NULL COMMENT '用户ID',
  `goods_id` int DEFAULT NULL COMMENT '商品ID',
  `time` varchar(255) DEFAULT NULL COMMENT '收藏时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `collect`
--

LOCK TABLES `collect` WRITE;
/*!40000 ALTER TABLE `collect` DISABLE KEYS */;
INSERT INTO `collect` VALUES (5,2,3,'2026-04-16 13:28:26'),(6,2,4,'2026-04-16 16:07:41'),(7,2,6,'2026-04-16 16:07:47'),(8,3,6,'2026-04-16 16:09:23'),(9,3,2,'2026-04-16 16:09:26');
/*!40000 ALTER TABLE `collect` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comment` (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL COMMENT '鐢ㄦ埛ID',
  `goods_id` int DEFAULT NULL COMMENT '鍟嗗搧ID',
  `content` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '璇勮?鍐呭?',
  `rate` int DEFAULT '5' COMMENT '璇勫垎:1-5',
  `time` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '璇勮?鏃堕棿',
  `reply` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '鍟嗗?鍥炲?',
  `hidden` int DEFAULT '0' COMMENT '鏄?惁闅愯棌:0鏄剧ず 1闅愯棌',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鍟嗗搧璇勪环琛';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
INSERT INTO `comment` VALUES (1,2,3,'可乐永远的神',5,'2026-04-17 22:59:41','感谢你的反馈',0),(6,2,3,'终于搞完订单功能',5,'2026-04-19 01:24:56',NULL,0),(7,2,3,'我这的累了',5,'2026-04-19 01:25:05',NULL,0),(8,2,3,'这是第四条',5,'2026-04-19 01:25:14',NULL,1),(9,2,3,'5是我的幸运数字',5,'2026-04-19 01:26:03','加油，未来是你的',0),(10,2,1,'坚果挺不错的',5,'2026-04-19 01:26:58',NULL,1),(11,2,1,'我还要搞个人中心和客服',5,'2026-04-19 01:27:16',NULL,0),(12,2,1,'没有人类了',5,'2026-04-19 01:27:22',NULL,1);
/*!40000 ALTER TABLE `comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `goods`
--

DROP TABLE IF EXISTS `goods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `goods` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '名称',
  `descr` varchar(255) DEFAULT NULL COMMENT '描述',
  `content` text COMMENT '详情介绍',
  `cover` varchar(255) DEFAULT NULL COMMENT '封面',
  `price` double(10,2) DEFAULT NULL COMMENT '价格',
  `store` int DEFAULT NULL COMMENT '库存',
  `user_id` int DEFAULT NULL COMMENT '添加人',
  `date` varchar(255) DEFAULT NULL COMMENT '上架日期',
  `type_id` int DEFAULT NULL COMMENT '分类ID',
  `state` varchar(255) DEFAULT NULL COMMENT '状态',
  `sales` int DEFAULT NULL COMMENT '销量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商品表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `goods`
--

LOCK TABLES `goods` WRITE;
/*!40000 ALTER TABLE `goods` DISABLE KEYS */;
INSERT INTO `goods` VALUES (1,'三只松鼠每日坚果礼盒','三只松鼠每日坚果孕妇健康混合干果果仁零食礼盒休闲食品节日送礼坚果礼盒 【4+3】每日坚果750g/30袋','<p>三只松鼠坚果，想吃你就来</p>','http://localhost:9999/file/download/三只松鼠.png',49.00,94,1,'2025-11-28 10:06:55',14,'上架',6),(2,'臻味高端纯坚果礼盒','臻味高端纯坚果礼盒6罐装1520g环球礼臻节日礼品坚果干果炒货团购送礼','','http://localhost:9999/file/download/1776248794387_三只松鼠.png',149.00,96,1,'2025-11-28 10:06:55',14,'上架',4),(3,'可口可乐（Coca-Cola）汽水饮料','可口可乐（Coca-Cola）汽水饮料 碳酸饮料 330ml*24摩登罐 新老包装随机发货','','http://localhost:9999/file/download/Snipaste_2026-04-15_09-39-31.png',3.00,88,1,'2025-11-28 10:06:55',15,'上架',12),(4,'Apple/苹果 iPhone 17','Apple/苹果 iPhone 17 256GB 白色 支持移动联通电信5G 双卡双待手机','','http://localhost:9999/file/download/苹果17.png',5999.00,97,1,'2025-11-28 10:06:55',16,'上架',3),(5,'稻香村稻香村新品坚果桃酥饼干','稻香村稻香村新品坚果桃酥饼干点心零食休闲办公室下午茶礼盒装送礼囤货 【坚果含量≥13%】坚果桃酥800','','http://localhost:9999/file/download/1776248826689_Snipaste_2026-04-15_09-39-31.png',26.00,100,1,'2025-11-28 10:04:53',14,'上架',0),(6,'颜小贝鲜牛乳黄油厚切吐司面包','颜小贝鲜牛乳黄油厚切吐司面包1000g 整箱手撕早餐零食代餐饱腹6种口味','','http://localhost:9999/file/download/1776248830789_三只松鼠.png',24.00,95,1,'2025-11-28 10:06:55',14,'上架',5),(7,'元朗鸡蛋卷','元朗鸡蛋卷 饼干礼盒曲奇休闲特产零食品糕点 广东老字号送老年人454g','','http://localhost:9999/file/download/1776248834424_苹果17.png',46.00,100,1,'2025-11-28 10:08:41',14,'上架',0),(8,'美味壹客全麦坚果欧包','美味壹客全麦坚果欧包无蔗糖休闲零食小面包早餐0添加代餐400g整箱8包','','http://localhost:9999/file/download/1776248840190_Snipaste_2026-04-15_09-39-31.png',11.00,98,1,'2025-11-28 10:10:21',14,'上架',2),(9,'推荐商品1',NULL,NULL,NULL,199.00,99,NULL,'2026-04-18',NULL,'上架',51),(10,'推荐商品2',NULL,NULL,NULL,299.00,100,NULL,'2026-04-18',NULL,'上架',60),(11,'推荐商品3',NULL,NULL,NULL,399.00,99,NULL,'2026-04-18',NULL,'上架',151),(12,'推荐商品4',NULL,NULL,NULL,499.00,100,NULL,'2026-04-18',NULL,'上架',80),(13,'推荐商品5',NULL,NULL,NULL,599.00,100,NULL,'2026-04-18',NULL,'上架',40),(14,'推荐商品6',NULL,NULL,NULL,699.00,100,NULL,'2026-04-18',NULL,'上架',120),(15,'推荐商品7',NULL,NULL,NULL,799.00,99,NULL,'2026-04-18',NULL,'上架',111),(16,'推荐商品8',NULL,NULL,NULL,899.00,97,NULL,'2026-04-18',NULL,'上架',33),(17,'推荐商品9',NULL,NULL,NULL,999.00,100,NULL,'2026-04-18',NULL,'上架',200),(18,'推荐商品10',NULL,NULL,NULL,1099.00,100,NULL,'2026-04-18',NULL,'上架',70),(19,'推荐商品11',NULL,NULL,NULL,1199.00,100,NULL,'2026-04-18',NULL,'上架',20),(20,'推荐商品12',NULL,NULL,NULL,1299.00,99,NULL,'2026-04-18',NULL,'上架',11);
/*!40000 ALTER TABLE `goods` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notice`
--

DROP TABLE IF EXISTS `notice`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notice` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '公告标题',
  `content` text COMMENT '公告内容',
  `time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `user_id` int DEFAULT NULL COMMENT '创建人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公告表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notice`
--

LOCK TABLES `notice` WRITE;
/*!40000 ALTER TABLE `notice` DISABLE KEYS */;
INSERT INTO `notice` VALUES (4,'电商平台上活动了','今天大促销，所有商品统统打折','2026-04-16 13:36:30',1),(5,'快完工了','终于块搞定了','2026-04-16 13:37:56',1),(7,'我如何才能进行退换货操作','请您在查收货物后的15天之内 发起售后。其中，收货 7天内 支持无理由退货退款（免审核）；超过 7 天在 15 天内的退换货申请，均需要等待商家人工审核。在保证商品完好的情况下，点击上方对应的“退货”或“换货”按钮即可发起申请。','2026-04-19 16:40:28',1);
/*!40000 ALTER TABLE `notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '商品名称',
  `order_no` varchar(255) DEFAULT NULL COMMENT '订单号',
  `goods_id` int DEFAULT NULL COMMENT '商品ID',
  `price` double(10,2) DEFAULT NULL COMMENT '总价',
  `nums` int DEFAULT NULL COMMENT '数量',
  `user_name` varchar(255) DEFAULT NULL COMMENT '姓名',
  `user_phone` varchar(255) DEFAULT NULL COMMENT '联系方式',
  `user_address` varchar(255) DEFAULT NULL COMMENT '地址',
  `time` varchar(255) DEFAULT NULL COMMENT '购买时间',
  `state` varchar(255) DEFAULT '待付款' COMMENT '订单状态',
  `user_id` int DEFAULT NULL COMMENT '用户ID',
  `receive_time` varchar(255) DEFAULT NULL COMMENT '收货时间',
  `send_time` varchar(255) DEFAULT NULL COMMENT '发货时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=78 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (73,'三只松鼠每日坚果礼盒','202604191757545802',1,49.00,1,'tom','13988776699','北京','2026-04-19 17:57:56','已退款',2,'2026-04-19 17:59:00','2026-04-19 17:58:40'),(74,'颜小贝鲜牛乳黄油厚切吐司面包','202604191758008643',6,24.00,1,'tom','13988776699','北京','2026-04-19 17:58:02','已完成',2,'2026-04-19 17:59:00','2026-04-19 17:58:41'),(75,'Apple/苹果 iPhone 17','202604191758076506',4,5999.00,1,'tom','13988776699','北京','2026-04-19 17:58:09','换货已完成',2,'2026-04-19 18:01:01','2026-04-19 18:00:22'),(76,'推荐商品8','202604191758149237',16,899.00,1,'tom','13988776699','北京','2026-04-19 17:58:16','已完成',2,'2026-04-19 18:01:04','2026-04-19 17:58:44'),(77,'推荐商品1','202604191758219772',9,199.00,1,'tom','13988776699','北京','2026-04-19 17:58:24','已完成',2,'2026-04-19 18:01:04','2026-04-19 18:00:27');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `type`
--

DROP TABLE IF EXISTS `type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `type` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `name` varchar(255) DEFAULT NULL COMMENT '商品分类名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=22 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='分类表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `type`
--

LOCK TABLES `type` WRITE;
/*!40000 ALTER TABLE `type` DISABLE KEYS */;
INSERT INTO `type` VALUES (14,'零食'),(15,'饮料'),(16,'数码产品'),(17,'女装'),(18,'男装'),(19,'家具'),(20,'办公用品'),(21,'美妆');
/*!40000 ALTER TABLE `type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '密码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '姓名',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '电话',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '地址',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '性别',
  `age` int DEFAULT NULL COMMENT '年龄',
  `infos` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '个人介绍',
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '角色',
  `account` double(10,2) DEFAULT '0.00' COMMENT '余额',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'admin','123','管理员','13677889988','admin@xxx.com','江苏南京','http://localhost:9999/file/download/汤姆.jpg','男',27,'我是管理员','ADMIN',99951.00),(2,'tom','123','汤姆','13988776699','jerry@qq.com','北京','http://localhost:9999/file/download/汤姆.jpg','男',24,'我爱你，亲爱的姑娘','USER',82050.47),(3,'jerry','123','杰瑞','15098765321','tom@qq.com','上海','http://localhost:9999/file/download/杰瑞.jpg','男',25,'我爱你，亲爱的姑娘','USER',0.00);
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-22  0:38:50
