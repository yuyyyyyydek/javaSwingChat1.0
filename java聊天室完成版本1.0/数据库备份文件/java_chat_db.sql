-- MySQL dump 10.13  Distrib 8.0.36, for Win64 (x86_64)
--
-- Host: localhost    Database: java_chat_db
-- ------------------------------------------------------
-- Server version	8.0.36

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
-- Table structure for table `friend_relationships`
--

DROP TABLE IF EXISTS `friend_relationships`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `friend_relationships` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user1` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `user2` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('pending','accepted','rejected') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_friendship` (`user1`,`user2`)
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `friend_relationships`
--

LOCK TABLES `friend_relationships` WRITE;
/*!40000 ALTER TABLE `friend_relationships` DISABLE KEYS */;
INSERT INTO `friend_relationships` VALUES (5,'用户145','用户329','pending','2025-09-24 05:33:33'),(6,'用户300','用户359','pending','2025-09-24 05:40:48'),(7,'用户805','用户975','pending','2025-09-24 06:37:25'),(8,'用户490','用户770','pending','2025-09-24 06:40:23'),(9,'用户11','用户351','pending','2025-09-24 06:42:34'),(10,'用户109','用户692','pending','2025-09-24 06:46:22'),(11,'用户101','用户953','pending','2025-09-24 06:48:29'),(12,'用户178','用户515','pending','2025-09-24 06:50:16'),(13,'用户306','用户582','pending','2025-09-24 07:00:29'),(14,'用户35','用户355','pending','2025-09-24 07:02:46'),(15,'用户711','用户744','pending','2025-09-24 07:19:00'),(16,'用户103','用户8','pending','2025-09-24 07:25:43'),(17,'用户670','用户888','pending','2025-09-24 07:36:16'),(18,'用户604','用户752','pending','2025-09-24 07:39:21'),(19,'用户301','用户303','pending','2025-09-24 07:53:37'),(20,'用户302','用户303','pending','2025-09-24 08:33:31'),(21,'用户300','用户303','pending','2025-09-24 08:33:37'),(22,'用户303','用户465','pending','2025-09-24 08:34:02'),(23,'用户297','用户303','pending','2025-09-24 08:38:40'),(25,'用户201','用户303','pending','2025-09-24 08:41:18'),(26,'用户202','用户303','pending','2025-09-24 08:41:27'),(28,'用户100','用户303','pending','2025-09-24 08:44:03'),(29,'用户101','用户303','pending','2025-09-24 08:44:06'),(30,'用户001','用户303','pending','2025-09-24 08:48:25'),(31,'用户003','用户303','pending','2025-09-24 08:48:26'),(32,'用户002','用户303','pending','2025-09-24 08:48:27'),(33,'用户298','用户300','pending','2025-09-29 13:08:03'),(34,'用户298','用户303','pending','2025-09-29 14:46:40'),(35,'299','用户303','pending','2025-10-05 19:01:18'),(36,'300','用户303','pending','2025-10-05 19:02:47'),(37,'301','用户303','pending','2025-10-05 19:06:17'),(38,'nan','用户303','pending','2025-10-05 20:50:29'),(39,'2000','nan','pending','2025-10-05 20:52:20');
/*!40000 ALTER TABLE `friend_relationships` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `friend_requests`
--

DROP TABLE IF EXISTS `friend_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `friend_requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `from_user` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `to_user` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('pending','accepted','rejected') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=63 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `friend_requests`
--

LOCK TABLES `friend_requests` WRITE;
/*!40000 ALTER TABLE `friend_requests` DISABLE KEYS */;
INSERT INTO `friend_requests` VALUES (5,'用户145','用户329','accepted','2025-09-24 05:33:33'),(6,'用户300','用户359','accepted','2025-09-24 05:40:48'),(7,'用户975','用户805','accepted','2025-09-24 06:37:25'),(8,'用户79','用户805','rejected','2025-09-24 06:37:59'),(9,'用户770','用户490','accepted','2025-09-24 06:40:23'),(10,'用户351','用户11','accepted','2025-09-24 06:42:34'),(11,'用户109','用户692','accepted','2025-09-24 06:46:22'),(12,'用户953','用户101','accepted','2025-09-24 06:48:29'),(13,'用户515','用户178','accepted','2025-09-24 06:50:16'),(14,'用户587','用户359','rejected','2025-09-24 06:52:50'),(15,'用户334','用户350','rejected','2025-09-24 06:54:45'),(16,'用户334','用户350','rejected','2025-09-24 06:55:03'),(17,'用户306','用户582','accepted','2025-09-24 07:00:29'),(18,'用户35','用户355','accepted','2025-09-24 07:02:46'),(19,'用户675','用户111','pending','2025-09-24 07:06:12'),(20,'用户711','用户744','accepted','2025-09-24 07:19:00'),(21,'用户8','用户103','accepted','2025-09-24 07:25:43'),(22,'用户888','用户670','accepted','2025-09-24 07:36:16'),(23,'用户604','用户752','accepted','2025-09-24 07:39:21'),(24,'用户302','用户303','accepted','2025-09-24 08:33:31'),(25,'用户300','用户303','accepted','2025-09-24 08:33:37'),(26,'用户301','用户303','accepted','2025-09-24 07:53:37'),(27,'用户302','用户303[自己]','pending','2025-09-24 07:41:27'),(28,'用户300','用户303','accepted','2025-09-24 08:33:37'),(29,'用户302','用户303','accepted','2025-09-24 08:33:31'),(30,'用户300','用户303','accepted','2025-09-24 08:33:37'),(31,'用户301','用户303','accepted','2025-09-24 07:53:37'),(32,'用户302','用户303','accepted','2025-09-24 08:33:31'),(33,'用户300','用户303','accepted','2025-09-24 08:33:37'),(34,'用户301','用户303','accepted','2025-09-24 07:53:37'),(35,'用户302','用户303','accepted','2025-09-24 08:33:31'),(36,'用户300','用户303','accepted','2025-09-24 08:33:37'),(37,'用户301','用户303','accepted','2025-09-24 07:53:37'),(38,'用户301','用户303','accepted','2025-09-24 07:53:37'),(39,'用户302','用户303','accepted','2025-09-24 08:33:31'),(40,'用户543','用户303','rejected','2025-09-24 08:34:00'),(41,'用户465','用户303','accepted','2025-09-24 08:34:02'),(42,'用户668','用户303','rejected','2025-09-24 08:33:58'),(43,'用户297','用户303','accepted','2025-09-24 08:38:40'),(45,'用户299','用户303','rejected','2025-09-24 08:38:53'),(46,'用户202','用户303','accepted','2025-09-24 08:41:27'),(48,'用户201','用户303','accepted','2025-09-24 08:41:18'),(49,'用户102','用户303','rejected','2025-09-24 08:44:11'),(50,'用户100','用户303','accepted','2025-09-24 08:44:03'),(51,'用户101','用户303','accepted','2025-09-24 08:44:06'),(52,'用户003','用户303','accepted','2025-09-24 08:48:26'),(53,'用户002','用户303','accepted','2025-09-24 08:48:27'),(54,'用户001','用户303','accepted','2025-09-24 08:48:25'),(55,'用户298','用户300','accepted','2025-09-29 13:08:03'),(56,'用户303','用户298','accepted','2025-09-29 14:46:40'),(57,'用户303','299','accepted','2025-10-05 19:01:18'),(58,'用户303','300','accepted','2025-10-05 19:02:47'),(59,'用户303','301','accepted','2025-10-05 19:06:17'),(60,'nan','用户303','accepted','2025-10-05 20:50:29'),(61,'nan','好友2000','pending','2025-10-05 20:51:04'),(62,'nan','2000','accepted','2025-10-05 20:52:20');
/*!40000 ALTER TABLE `friend_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `group_messages`
--

DROP TABLE IF EXISTS `group_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `group_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sender` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `message` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `timestamp` datetime DEFAULT CURRENT_TIMESTAMP,
  `deleted_by` text COLLATE utf8mb4_unicode_ci COMMENT '记录删除此消息的用户名，多个用逗号分隔',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `group_messages`
--

LOCK TABLES `group_messages` WRITE;
/*!40000 ALTER TABLE `group_messages` DISABLE KEYS */;
INSERT INTO `group_messages` VALUES (16,'用户303','还会有一条','2025-10-06 04:07:47',NULL),(17,'用户303','我很好','2025-10-06 04:47:05',NULL),(18,'nan','我是nan','2025-10-06 04:47:46',NULL),(19,'nan','我很好','2025-10-06 04:47:48',NULL);
/*!40000 ALTER TABLE `group_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `private_messages`
--

DROP TABLE IF EXISTS `private_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `private_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `sender` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `receiver` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `message` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `timestamp` datetime DEFAULT CURRENT_TIMESTAMP,
  `deleted_by_sender` bit(1) DEFAULT b'0',
  `deleted_by_receiver` bit(1) DEFAULT b'0',
  `is_read` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=229 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `private_messages`
--

LOCK TABLES `private_messages` WRITE;
/*!40000 ALTER TABLE `private_messages` DISABLE KEYS */;
INSERT INTO `private_messages` VALUES (47,'用户298','用户854','你好啊854','2025-09-29 15:13:54',_binary '\0',_binary '\0',1),(48,'用户298','用户854','你好 你们好','2025-09-29 15:14:24',_binary '\0',_binary '\0',1),(49,'用户298','用户854','你好你们好','2025-09-29 15:14:32',_binary '\0',_binary '\0',1),(50,'用户298','用户854','我靠了   重复消息','2025-09-29 15:14:56',_binary '\0',_binary '\0',1),(54,'用户303','用户300','你好啊300','2025-09-29 15:50:53',_binary '\0',_binary '',1),(55,'用户300','用户303','你也好','2025-09-29 15:51:01',_binary '',_binary '\0',1),(56,'用户303','用户300','我也好','2025-09-29 15:51:16',_binary '\0',_binary '',1),(57,'用户303','用户300','啊哈哈哈','2025-09-29 15:51:22',_binary '\0',_binary '',1),(58,'用户303','用户300','...','2025-09-29 15:51:28',_binary '\0',_binary '',1),(59,'用户303','用户300','哈哈哈','2025-09-29 15:51:35',_binary '\0',_binary '',1),(60,'用户300','用户303','....','2025-09-29 15:53:56',_binary '',_binary '\0',1),(61,'用户300','用户303','.5','2025-09-29 15:54:07',_binary '',_binary '\0',1),(62,'用户300','用户303','你好啊','2025-09-29 15:57:01',_binary '',_binary '\0',1),(63,'用户303','用户300','你也好','2025-09-29 15:57:06',_binary '\0',_binary '',1),(64,'用户300','用户303','我号','2025-09-29 15:57:13',_binary '',_binary '\0',1),(65,'用户300','用户303','我好','2025-09-29 15:57:16',_binary '',_binary '\0',1),(66,'用户303','用户300','你好啊','2025-09-29 16:07:26',_binary '\0',_binary '',1),(67,'用户303','用户300','你好','2025-09-29 16:07:31',_binary '\0',_binary '',1),(68,'用户300','用户303','你也好','2025-09-29 16:07:36',_binary '',_binary '\0',1),(69,'用户300','用户303','你好','2025-09-29 16:07:43',_binary '\0',_binary '\0',1),(70,'用户300','用户303','你1','2025-09-29 16:07:50',_binary '\0',_binary '\0',1),(71,'用户300','用户303','你好2','2025-09-29 16:07:52',_binary '\0',_binary '\0',1),(72,'用户300','用户303','你好啊3','2025-09-29 16:07:54',_binary '\0',_binary '\0',1),(78,'用户303','用户300','你好啊300','2025-09-29 20:52:04',_binary '\0',_binary '\0',1),(79,'用户300','用户303','你好啊 303','2025-09-29 20:52:16',_binary '\0',_binary '\0',1),(82,'用户303','用户300','你好吗哥哥','2025-09-29 21:02:11',_binary '\0',_binary '\0',1),(83,'用户300','用户303','我好啊弟弟','2025-09-29 21:02:20',_binary '\0',_binary '\0',1),(84,'用户300','用户303','你咋样了','2025-09-29 21:02:33',_binary '\0',_binary '\0',1),(85,'用户300','用户303','咋不回复我了','2025-09-29 21:02:40',_binary '\0',_binary '\0',1),(86,'用户303','用户300','哈哈哈','2025-09-29 21:02:45',_binary '\0',_binary '\0',1),(120,'用户300','用户298','删除了我把','2025-09-29 21:33:07',_binary '\0',_binary '\0',1),(121,'用户298','用户300','对啊','2025-09-29 21:33:12',_binary '\0',_binary '\0',1),(128,'用户303','用户298','你好啊','2025-09-29 21:52:07',_binary '\0',_binary '\0',1),(129,'用户298','用户303','我服了','2025-09-29 21:57:54',_binary '\0',_binary '\0',1),(130,'MARK_PRIVATE_READ:用户303:用户300','用户300','你好啊','2025-10-06 02:05:59',_binary '\0',_binary '\0',0),(131,'用户300','用户303','3你好303  我是300','2025-10-06 02:14:19',_binary '\0',_binary '\0',1),(132,'用户303','303','你好啊','2025-10-06 02:54:34',_binary '\0',_binary '\0',1),(133,'303','用户303','你好啊','2025-10-06 02:54:40',_binary '\0',_binary '\0',1),(134,'用户303','303','我很好','2025-10-06 02:54:45',_binary '\0',_binary '\0',1),(135,'303','用户303','你好啊用户 303   我是303','2025-10-06 03:21:20',_binary '\0',_binary '\0',1),(136,'用户303','303','是吗？','2025-10-06 03:21:31',_binary '\0',_binary '\0',1),(137,'用户303','303','我很喜欢你的','2025-10-06 03:21:34',_binary '\0',_binary '\0',1),(138,'303','用户303','我也是','2025-10-06 03:21:36',_binary '\0',_binary '\0',1),(139,'用户303','303','还在吗','2025-10-06 03:21:41',_binary '\0',_binary '\0',1),(140,'303','用户303','在','2025-10-06 03:21:46',_binary '\0',_binary '\0',1),(197,'nan','lin','我是nan  你是谁','2025-10-06 04:48:53',_binary '\0',_binary '\0',1),(198,'lin','nan','我是lin  你是nan吗？','2025-10-06 04:49:22',_binary '\0',_binary '\0',1),(199,'nan','lin','威卡威看见我','2025-10-06 04:49:32',_binary '\0',_binary '\0',1),(200,'nan','lin','尾款我请客几千万','2025-10-06 04:49:33',_binary '\0',_binary '\0',1),(201,'nan','lin','色弱的温柔','2025-10-06 04:49:41',_binary '\0',_binary '\0',1),(202,'lin','nan','我问问','2025-10-06 04:52:44',_binary '\0',_binary '\0',1),(210,'用户303','2000','问的人寄回去开进去我看','2025-10-06 04:53:48',_binary '\0',_binary '\0',0),(211,'用户303','2000','人多可千万看人家群文件','2025-10-06 04:53:50',_binary '\0',_binary '\0',0),(212,'用户303','2000','请问看人家hip我饿请假人','2025-10-06 04:53:51',_binary '\0',_binary '\0',0),(213,'用户303','2000','我请客然后温柔','2025-10-06 04:53:52',_binary '\0',_binary '\0',0),(214,'nan','用户303','你好啊  303','2025-10-06 04:54:29',_binary '\0',_binary '',1),(215,'nan','用户303','我是张某人','2025-10-06 04:54:45',_binary '\0',_binary '\0',1),(216,'用户303','nan','我是李某人','2025-10-06 04:54:56',_binary '\0',_binary '\0',1),(217,'nan','用户303','好的','2025-10-06 04:54:59',_binary '\0',_binary '\0',1),(218,'用户298','用户303','你好啊陌生人','2025-10-06 05:20:48',_binary '\0',_binary '\0',1),(219,'用户298','用户303','我是渣渣辉','2025-10-06 05:20:51',_binary '\0',_binary '\0',1),(220,'用户298','用户303','哈哈哈','2025-10-06 05:20:53',_binary '\0',_binary '\0',1),(221,'用户298','用户303','qwerewq','2025-10-06 05:20:55',_binary '\0',_binary '\0',1),(222,'用户298','用户303','gerytrey','2025-10-06 05:21:01',_binary '\0',_binary '\0',1),(223,'用户298','nan','ahahahah','2025-10-06 05:21:19',_binary '\0',_binary '\0',0),(224,'用户298','nan','wermjqwlr','2025-10-06 05:21:20',_binary '\0',_binary '\0',0),(225,'用户298','nan','wereqwr','2025-10-06 05:21:21',_binary '\0',_binary '\0',0),(226,'用户298','nan','ewrtwe','2025-10-06 05:21:22',_binary '\0',_binary '\0',0),(227,'用户298','nan','etrewqtrf','2025-10-06 05:21:22',_binary '\0',_binary '\0',0),(228,'用户298','nan','ewtrfwet','2025-10-06 05:21:23',_binary '\0',_binary '\0',0);
/*!40000 ALTER TABLE `private_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  `password` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `create_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`username`),
  UNIQUE KEY `ux_users_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES ('123','123','2025-10-05 19:28:26'),('2000','123','2025-10-05 20:51:57'),('299','123','2025-10-05 19:00:54'),('300','123','2025-10-05 19:02:41'),('301','123','2025-10-05 19:06:12'),('303','123','2025-10-05 18:54:01'),('lin','123','2025-10-05 20:46:25'),('nan','123','2025-10-05 20:05:24'),('用户2000','123','2025-10-05 20:51:20'),('用户298','123','2025-10-05 18:18:12'),('用户299','299','2025-10-05 18:42:35'),('用户300','123','2025-10-05 18:05:44'),('用户303','123','2025-10-05 17:57:21');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-12-17 20:02:22
