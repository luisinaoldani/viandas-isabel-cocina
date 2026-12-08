CREATE DATABASE  IF NOT EXISTS `viandas` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `viandas`;
-- MySQL dump 10.13  Distrib 8.0.45, for Win64 (x86_64)
--
-- Host: localhost    Database: viandas
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `detalle_pedido`
--

DROP TABLE IF EXISTS `detalle_pedido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalle_pedido` (
  `numero` int unsigned NOT NULL,
  `idVianda` int NOT NULL,
  `cantidad` int NOT NULL,
  `precioUnitario` double unsigned NOT NULL,
  PRIMARY KEY (`numero`,`idVianda`),
  KEY `fk_detalle_vianda` (`idVianda`),
  KEY `fk_detalle_pedido_idx` (`numero`),
  CONSTRAINT `fk_detalle_pedido` FOREIGN KEY (`numero`) REFERENCES `pedido` (`numero`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_detalle_vianda` FOREIGN KEY (`idVianda`) REFERENCES `vianda` (`idVianda`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalle_pedido`
--

LOCK TABLES `detalle_pedido` WRITE;
/*!40000 ALTER TABLE `detalle_pedido` DISABLE KEYS */;
INSERT INTO `detalle_pedido` VALUES (7,5,3,18000),(7,6,2,19000),(8,4,2,4500),(8,6,1,19000);
/*!40000 ALTER TABLE `detalle_pedido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ingrediente`
--

DROP TABLE IF EXISTS `ingrediente`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ingrediente` (
  `idIngrediente` int unsigned NOT NULL AUTO_INCREMENT,
  `codigo` varchar(100) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `stock` double unsigned NOT NULL,
  `unidadMedida` varchar(100) NOT NULL,
  PRIMARY KEY (`idIngrediente`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ingrediente`
--

LOCK TABLES `ingrediente` WRITE;
/*!40000 ALTER TABLE `ingrediente` DISABLE KEYS */;
INSERT INTO `ingrediente` VALUES (1,'fidsec','Fideos secos',1000,'gramo'),(2,'panral','Pan rallado',500,'gramo'),(3,'pecpollo','Pechuga de pollo',2000000000,'gramo'),(4,'wevo','Huevo',20,'entero');
/*!40000 ALTER TABLE `ingrediente` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ingrediente_vianda`
--

DROP TABLE IF EXISTS `ingrediente_vianda`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ingrediente_vianda` (
  `idVianda` int NOT NULL,
  `idIngrediente` int unsigned NOT NULL,
  `cantidad` double unsigned NOT NULL,
  PRIMARY KEY (`idVianda`,`idIngrediente`),
  KEY `idIngrediente_idx` (`idIngrediente`),
  CONSTRAINT `idIngrediente` FOREIGN KEY (`idIngrediente`) REFERENCES `ingrediente` (`idIngrediente`),
  CONSTRAINT `idVianda` FOREIGN KEY (`idVianda`) REFERENCES `vianda` (`idVianda`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ingrediente_vianda`
--

LOCK TABLES `ingrediente_vianda` WRITE;
/*!40000 ALTER TABLE `ingrediente_vianda` DISABLE KEYS */;
/*!40000 ALTER TABLE `ingrediente_vianda` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedido`
--

DROP TABLE IF EXISTS `pedido`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedido` (
  `numero` int unsigned NOT NULL AUTO_INCREMENT,
  `fechaRealizado` datetime DEFAULT NULL,
  `fechaEntrega` datetime DEFAULT NULL,
  `fechaCancelacion` datetime DEFAULT NULL,
  `estado` varchar(45) DEFAULT NULL,
  `idCliente` int unsigned NOT NULL,
  PRIMARY KEY (`numero`),
  KEY `fk_id_cliente_idx` (`idCliente`),
  CONSTRAINT `fk_id_cliente` FOREIGN KEY (`idCliente`) REFERENCES `usuario` (`idUsuario`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedido`
--

LOCK TABLES `pedido` WRITE;
/*!40000 ALTER TABLE `pedido` DISABLE KEYS */;
INSERT INTO `pedido` VALUES (7,'2026-09-16 00:00:00','2026-09-22 00:00:00',NULL,'CONFIRMADO',1),(8,'2026-09-16 00:00:00','2026-09-18 00:00:00',NULL,'PENDIENTE_CONFIRMACION',3);
/*!40000 ALTER TABLE `pedido` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `usuario`
--

DROP TABLE IF EXISTS `usuario`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuario` (
  `idUsuario` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `apellido` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(64) NOT NULL,
  `rol` varchar(45) NOT NULL,
  `cuit` varchar(13) DEFAULT NULL,
  `nombreNegocio` varchar(100) DEFAULT NULL,
  `telefono` varchar(15) DEFAULT NULL,
  `domicilio` varchar(100) DEFAULT NULL,
  `diaPedidoSemanal` varchar(45) DEFAULT NULL,
  `cantEmpleados` int DEFAULT NULL,
  PRIMARY KEY (`idUsuario`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `usuario`
--

LOCK TABLES `usuario` WRITE;
/*!40000 ALTER TABLE `usuario` DISABLE KEYS */;
INSERT INTO `usuario` VALUES (1,'Mariano','Pater','mp2000@gmail.com','1111111','Administrador',NULL,NULL,NULL,NULL,NULL,NULL),(2,'Pepito','Gomez','pepito@gmail.com','2222222','Mayorista','12-3456789-01','Cotillones Arlequin','3412450034','Mendoza 1567',NULL,NULL),(3,'Julieta','Olguin','julieta22@gmail.com','3333333','Empresa','11-2222222-33','PwC','3417768340','Madres Pl. 25 de Mayo 3020','Viernes',40);
/*!40000 ALTER TABLE `usuario` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vianda`
--

DROP TABLE IF EXISTS `vianda`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `vianda` (
  `idVianda` int NOT NULL AUTO_INCREMENT,
  `nombre` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `precioUnitario` double unsigned NOT NULL,
  `tipo` varchar(100) NOT NULL,
  `activa` tinyint NOT NULL,
  PRIMARY KEY (`idVianda`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vianda`
--

LOCK TABLES `vianda` WRITE;
/*!40000 ALTER TABLE `vianda` DISABLE KEYS */;
INSERT INTO `vianda` VALUES (4,'Buldak','Ramen instantÃÂ¡neo coreano',4500,'Vegano',1),(5,'Milanesa con papas','Milanesa de carne con papas fritas',18000,'Carne',1),(6,'Tallarines con Bolognesa','Tallarines al huevo con salsa Bolognesa',19000,'Carne',1);
/*!40000 ALTER TABLE `vianda` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 13:25:29
