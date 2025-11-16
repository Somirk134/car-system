-- 车辆保养维修记录系统数据库
CREATE DATABASE IF NOT EXISTS car_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE car_system;

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `role` VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT '角色：admin-管理员，user-普通员工',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 客户表
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '客户ID',
  `name` VARCHAR(50) NOT NULL COMMENT '客户姓名',
  `phone` VARCHAR(20) NOT NULL COMMENT '手机号',
  `id_card` VARCHAR(30) DEFAULT NULL COMMENT '身份证号',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_phone` (`phone`),
  KEY `idx_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 车辆表
DROP TABLE IF EXISTS `vehicle`;
CREATE TABLE `vehicle` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '车辆ID',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `plate_number` VARCHAR(20) NOT NULL COMMENT '车牌号',
  `brand` VARCHAR(50) NOT NULL COMMENT '品牌',
  `model` VARCHAR(50) NOT NULL COMMENT '车型',
  `color` VARCHAR(20) DEFAULT NULL COMMENT '颜色',
  `vin` VARCHAR(50) DEFAULT NULL COMMENT '车架号',
  `engine_number` VARCHAR(50) DEFAULT NULL COMMENT '发动机号',
  `purchase_date` DATE DEFAULT NULL COMMENT '购买日期',
  `mileage` INT DEFAULT 0 COMMENT '当前里程（公里）',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plate_number` (`plate_number`),
  KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车辆表';

-- 保养记录表
DROP TABLE IF EXISTS `maintenance_record`;
CREATE TABLE `maintenance_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '保养记录ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `maintenance_date` DATETIME NOT NULL COMMENT '保养日期',
  `maintenance_type` VARCHAR(50) NOT NULL COMMENT '保养类型',
  `maintenance_items` TEXT NOT NULL COMMENT '保养项目',
  `mileage` INT DEFAULT NULL COMMENT '当前里程',
  `cost` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '保养费用',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '经办人',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_vehicle_id` (`vehicle_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_maintenance_date` (`maintenance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='保养记录表';

-- 维修记录表
DROP TABLE IF EXISTS `repair_record`;
CREATE TABLE `repair_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '维修记录ID',
  `vehicle_id` BIGINT NOT NULL COMMENT '车辆ID',
  `customer_id` BIGINT NOT NULL COMMENT '客户ID',
  `fault_description` TEXT NOT NULL COMMENT '故障描述',
  `repair_plan` TEXT DEFAULT NULL COMMENT '维修方案',
  `repair_items` TEXT DEFAULT NULL COMMENT '维修项目',
  `start_time` DATETIME NOT NULL COMMENT '开始维修时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '完成维修时间',
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT '状态：pending-待维修，repairing-维修中，completed-已完成',
  `cost` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '维修费用',
  `operator` VARCHAR(50) DEFAULT NULL COMMENT '维修人员',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_vehicle_id` (`vehicle_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- 插入默认管理员账号（密码：admin123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role`, `status`) 
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '系统管理员', '13800138000', 'admin', 1);

-- 插入普通员工账号（密码：user123）
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `phone`, `role`, `status`) 
VALUES ('user', 'b7fdb35106dce61a11652cb0f02672ba40860d7ac48d0db3f1feff6c621b7fe4', '普通员工', '13900139000', 'user', 1);

-- 插入示例客户数据
INSERT INTO `customer` (`name`, `phone`, `id_card`, `address`) VALUES
('张三', '13812345678', '110101199001011234', '北京市朝阳区xx街道'),
('李四', '13987654321', '310101199002021234', '上海市浦东新区xx路'),
('王五', '13698765432', '440101199003031234', '广州市天河区xx大道');

-- 插入示例车辆数据
INSERT INTO `vehicle` (`customer_id`, `plate_number`, `brand`, `model`, `color`, `purchase_date`, `mileage`) VALUES
(1, '京A12345', '宝马', 'BMW 320Li', '黑色', '2020-05-15', 35000),
(2, '沪B67890', '奔驰', 'Mercedes-Benz C260', '白色', '2021-03-20', 28000),
(3, '粤C11111', '奥迪', 'Audi A4L', '银色', '2019-08-10', 52000);

