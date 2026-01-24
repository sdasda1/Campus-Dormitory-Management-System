-- ============================================
-- 校园宿舍管理系统 - 数据库初始化脚本
-- ============================================

-- -------------------------------------------
-- 1. 用户表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `user_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码（加密）',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `student_no` VARCHAR(30) DEFAULT NULL COMMENT '学号',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `gender` INT DEFAULT NULL COMMENT '性别：1-男，2-女',
    `role` INT DEFAULT 1 COMMENT '角色：1-学生，2-宿管员，3-管理员',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `status` INT DEFAULT 1 COMMENT '状态：1-正常，0-禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`user_id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- -------------------------------------------
-- 2. 宿舍楼表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `building` (
    `building_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '宿舍楼ID',
    `building_name` VARCHAR(50) NOT NULL COMMENT '宿舍楼名称',
    `building_code` VARCHAR(20) NOT NULL COMMENT '宿舍楼编码',
    `total_floors` INT DEFAULT 1 COMMENT '总楼层数',
    `total_rooms` INT DEFAULT 0 COMMENT '总房间数',
    `gender_type` INT DEFAULT 1 COMMENT '性别类型：1-男生宿舍，2-女生宿舍，3-混合',
    `manager_id` BIGINT DEFAULT NULL COMMENT '宿管员ID',
    `address` VARCHAR(200) DEFAULT NULL COMMENT '宿舍楼地址',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '备注说明',
    `status` INT DEFAULT 1 COMMENT '状态：1-正常使用，0-停用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`building_id`),
    UNIQUE KEY `uk_building_code` (`building_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍楼表';

-- -------------------------------------------
-- 3. 房间表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `room` (
    `room_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '房间ID',
    `building_id` BIGINT NOT NULL COMMENT '所属宿舍楼ID',
    `room_code` VARCHAR(20) NOT NULL COMMENT '房间编号',
    `floor` INT NOT NULL COMMENT '所在楼层',
    `bed_count` INT DEFAULT 4 COMMENT '床位数',
    `current_count` INT DEFAULT 0 COMMENT '当前入住人数',
    `room_type` INT DEFAULT 1 COMMENT '房间类型：1-普通宿舍，2-研究生宿舍，3-留学生宿舍',
    `has_bathroom` INT DEFAULT 0 COMMENT '是否有独立卫生间：1-有，0-无',
    `has_air_conditioner` INT DEFAULT 0 COMMENT '是否有空调：1-有，0-无',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '住宿费用（每学年）',
    `status` INT DEFAULT 1 COMMENT '状态：1-可入住，2-已满，3-维修中，0-停用',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '备注说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`room_id`),
    KEY `idx_building_id` (`building_id`),
    KEY `idx_floor` (`floor`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

-- -------------------------------------------
-- 4. 入住记录表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `check_in` (
    `check_in_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '入住记录ID',
    `user_id` BIGINT NOT NULL COMMENT '学生ID',
    `building_id` BIGINT NOT NULL COMMENT '宿舍楼ID',
    `room_id` BIGINT NOT NULL COMMENT '房间ID',
    `bed_number` INT DEFAULT NULL COMMENT '床位号',
    `check_in_date` DATE NOT NULL COMMENT '入住日期',
    `expected_checkout_date` DATE DEFAULT NULL COMMENT '预计退宿日期',
    `actual_checkout_date` DATE DEFAULT NULL COMMENT '实际退宿日期',
    `status` INT DEFAULT 1 COMMENT '状态：1-在住，2-已退宿，3-换宿中',
    `academic_year` VARCHAR(20) DEFAULT NULL COMMENT '学年',
    `semester` INT DEFAULT 1 COMMENT '学期：1-第一学期，2-第二学期',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`check_in_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_building_id` (`building_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入住记录表';

-- -------------------------------------------
-- 5. 换宿申请表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `room_change` (
    `change_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '换宿申请ID',
    `user_id` BIGINT NOT NULL COMMENT '申请学生ID',
    `old_room_id` BIGINT NOT NULL COMMENT '原房间ID',
    `new_room_id` BIGINT NOT NULL COMMENT '目标房间ID',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '换宿原因',
    `status` INT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已完成',
    `reviewer_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `review_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核意见',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`change_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_old_room_id` (`old_room_id`),
    KEY `idx_new_room_id` (`new_room_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='换宿申请表';

-- -------------------------------------------
-- 6. 报修申请表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `repair` (
    `repair_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '报修ID',
    `user_id` BIGINT NOT NULL COMMENT '申请人ID',
    `building_id` BIGINT NOT NULL COMMENT '宿舍楼ID',
    `room_id` BIGINT NOT NULL COMMENT '房间ID',
    `repair_type` INT DEFAULT 5 COMMENT '报修类型：1-水电，2-门窗，3-家具，4-网络，5-其他',
    `title` VARCHAR(100) NOT NULL COMMENT '报修标题',
    `description` VARCHAR(1000) DEFAULT NULL COMMENT '问题描述',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '图片URL（多个用逗号分隔）',
    `urgency` INT DEFAULT 1 COMMENT '紧急程度：1-一般，2-紧急，3-非常紧急',
    `status` INT DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成，3-已取消',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handle_time` DATETIME DEFAULT NULL COMMENT '开始处理时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `handle_result` VARCHAR(500) DEFAULT NULL COMMENT '处理结果说明',
    `rating` INT DEFAULT NULL COMMENT '满意度评分：1-5星',
    `rating_comment` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`repair_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_building_id` (`building_id`),
    KEY `idx_status` (`status`),
    KEY `idx_repair_type` (`repair_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修申请表';

-- -------------------------------------------
-- 7. 宿舍评分表
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `room_score` (
    `score_id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评分ID',
    `building_id` BIGINT NOT NULL COMMENT '宿舍楼ID',
    `room_id` BIGINT NOT NULL COMMENT '房间ID',
    `check_date` DATE NOT NULL COMMENT '检查日期',
    `hygiene_score` INT DEFAULT 0 COMMENT '卫生评分（0-100）',
    `safety_score` INT DEFAULT 0 COMMENT '安全评分（0-100）',
    `discipline_score` INT DEFAULT 0 COMMENT '纪律评分（0-100）',
    `total_score` INT DEFAULT 0 COMMENT '总分',
    `grade` VARCHAR(10) DEFAULT NULL COMMENT '等级：A/B/C/D',
    `checker_id` BIGINT NOT NULL COMMENT '检查人ID',
    `images` VARCHAR(1000) DEFAULT NULL COMMENT '检查图片',
    `comment` VARCHAR(500) DEFAULT NULL COMMENT '评语',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
    `deleted` INT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`score_id`),
    KEY `idx_room_id` (`room_id`),
    KEY `idx_building_id` (`building_id`),
    KEY `idx_check_date` (`check_date`),
    KEY `idx_checker_id` (`checker_id`),
    UNIQUE KEY `uk_room_date` (`room_id`, `check_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍评分表';

-- -------------------------------------------
-- 初始化测试数据（可选）
-- -------------------------------------------

-- 插入测试宿舍楼数据
INSERT INTO `building` (`building_name`, `building_code`, `total_floors`, `total_rooms`, `gender_type`, `address`, `status`) VALUES
('1号楼', 'B001', 6, 120, 1, '校园东区', 1),
('2号楼', 'B002', 6, 120, 1, '校园东区', 1),
('3号楼', 'B003', 6, 120, 2, '校园西区', 1),
('4号楼', 'B004', 6, 120, 2, '校园西区', 1);

-- 插入测试房间数据（1号楼1-2层部分房间）
INSERT INTO `room` (`building_id`, `room_code`, `floor`, `bed_count`, `room_type`, `has_bathroom`, `has_air_conditioner`, `price`, `status`) VALUES
(1, '101', 1, 4, 1, 1, 1, 1200.00, 1),
(1, '102', 1, 4, 1, 1, 1, 1200.00, 1),
(1, '103', 1, 4, 1, 1, 1, 1200.00, 1),
(1, '104', 1, 6, 1, 0, 0, 800.00, 1),
(1, '105', 1, 6, 1, 0, 0, 800.00, 1),
(1, '201', 2, 4, 1, 1, 1, 1200.00, 1),
(1, '202', 2, 4, 1, 1, 1, 1200.00, 1),
(1, '203', 2, 4, 1, 1, 1, 1200.00, 1),
(1, '204', 2, 6, 1, 0, 0, 800.00, 1),
(1, '205', 2, 6, 1, 0, 0, 800.00, 1);
