-- 智能会议系统完整数据库初始化脚本
-- 包含所有核心业务表和权限管理表
-- 执行顺序：先运行此文件即可完成所有表创建

-- ========================================
-- 1. 核心业务表
-- ========================================

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `real_name` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '真实姓名',
  `user_type` int(11) DEFAULT '0' COMMENT '用户类型：0-普通用户，1-管理员',
  `status` int(11) DEFAULT '1' COMMENT '状态：0-禁用，1-启用',
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 会议室表
DROP TABLE IF EXISTS `meeting_room`;
CREATE TABLE `meeting_room` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会议室ID',
  `room_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会议室名称',
  `room_location` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会议室位置',
  `capacity` int(11) NOT NULL COMMENT '容纳人数',
  `equipment` text COLLATE utf8mb4_unicode_ci COMMENT '设备配置',
  `status` int(11) DEFAULT '1' COMMENT '状态：0-禁用，1-启用，2-维护',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_room_name` (`room_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会议室表';

-- 智能设备表
DROP TABLE IF EXISTS `smart_device`;
CREATE TABLE `smart_device` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `device_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备名称',
  `device_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '设备类型',
  `room_id` bigint(20) DEFAULT NULL COMMENT '所属会议室ID',
  `status` int(11) DEFAULT '0' COMMENT '设备状态：0-关闭，1-开启',
  `online` int(11) DEFAULT '0' COMMENT '在线状态：0-离线，1-在线',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='智能设备表';

-- 预约记录表
DROP TABLE IF EXISTS `meeting_reservation`;
CREATE TABLE `meeting_reservation` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '预约ID',
  `user_id` bigint(20) NOT NULL COMMENT '预约人ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '会议主题',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT '会议描述',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `attendee_count` int(11) DEFAULT '0' COMMENT '参会人数',
  `status` int(11) DEFAULT '0' COMMENT '状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_time_range` (`start_time`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约记录表';

-- 故障报告表
DROP TABLE IF EXISTS `fault_report`;
CREATE TABLE `fault_report` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '故障ID',
  `room_id` bigint(20) NOT NULL COMMENT '会议室ID',
  `device_id` bigint(20) DEFAULT NULL COMMENT '设备ID',
  `fault_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '故障类型',
  `fault_description` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '故障描述',
  `reporter_id` bigint(20) NOT NULL COMMENT '上报人ID',
  `status` int(11) DEFAULT '0' COMMENT '状态：0-待处理，1-处理中，2-已解决',
  `urgency_level` int(11) DEFAULT '1' COMMENT '紧急程度：1-低，2-中，3-高',
  `handle_description` text COLLATE utf8mb4_unicode_ci COMMENT '处理说明',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` int(11) DEFAULT '0' COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_room_id` (`room_id`),
  KEY `idx_device_id` (`device_id`),
  KEY `idx_reporter_id` (`reporter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='故障报告表';

-- ========================================
-- 2. 权限管理表 (RBAC)
-- ========================================

-- 权限表
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `permission_code` varchar(100) NOT NULL COMMENT '权限编码',
  `permission_name` varchar(100) NOT NULL COMMENT '权限名称',
  `description` varchar(500) DEFAULT NULL COMMENT '权限描述',
  `permission_type` varchar(50) DEFAULT 'menu' COMMENT '权限类型：menu-菜单，button-按钮，api-接口',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父权限ID',
  `path` varchar(200) DEFAULT NULL COMMENT '权限路径',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `enabled` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色表
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_code` varchar(50) NOT NULL COMMENT '角色编码',
  `role_name` varchar(100) NOT NULL COMMENT '角色名称',
  `description` varchar(500) DEFAULT NULL COMMENT '角色描述',
  `data_scope` varchar(50) DEFAULT 'all' COMMENT '数据权限范围：all-全部，dept-部门，self-个人',
  `enabled` tinyint(1) DEFAULT '1' COMMENT '是否启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户角色关联表
DROP TABLE IF EXISTS `user_role`;
CREATE TABLE `user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 角色权限关联表
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint(20) NOT NULL COMMENT '角色ID',
  `permission_id` bigint(20) NOT NULL COMMENT '权限ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- ========================================
-- 3. 其他业务表
-- ========================================

-- 用户通知表
DROP TABLE IF EXISTS `user_notification`;
CREATE TABLE `user_notification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` bigint(20) NOT NULL COMMENT '接收用户ID',
  `type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知类型',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知标题',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '通知内容',
  `status` int(11) DEFAULT '0' COMMENT '状态：0-未读，1-已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户通知表';

-- 用户行为表
DROP TABLE IF EXISTS `user_behavior`;
CREATE TABLE `user_behavior` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '行为ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `action_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '行为类型',
  `target_id` bigint(20) DEFAULT NULL COMMENT '目标ID',
  `action_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '行为时间',
  `ip_address` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'IP地址',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_action_time` (`action_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为表';

-- ========================================
-- 4. 初始数据插入
-- ========================================

-- 插入默认角色
INSERT INTO `role` (`role_code`, `role_name`, `description`) VALUES
('ADMIN', '管理员', '系统管理员，拥有所有权限'),
('USER', '普通用户', '普通用户，基础使用权限');

-- 插入基础权限
INSERT INTO `permission` (`permission_code`, `permission_name`, `description`, `permission_type`) VALUES
-- 用户管理权限
('user:view', '用户查看', '查看用户列表和详情', 'menu'),
('user:add', '用户新增', '新增用户', 'button'),
('user:edit', '用户编辑', '编辑用户信息', 'button'),
('user:delete', '用户删除', '删除用户', 'button'),
-- 会议室管理权限
('room:view', '会议室查看', '查看会议室列表和详情', 'menu'),
('room:add', '会议室新增', '新增会议室', 'button'),
('room:edit', '会议室编辑', '编辑会议室信息', 'button'),
('room:delete', '会议室删除', '删除会议室', 'button'),
-- 预约管理权限
('reservation:view', '预约查看', '查看预约列表和详情', 'menu'),
('reservation:add', '预约新增', '新增预约', 'button'),
('reservation:edit', '预约编辑', '编辑预约信息', 'button'),
('reservation:delete', '预约删除', '删除预约', 'button'),
('reservation:audit', '预约审核', '审核预约申请', 'button'),
-- 设备管理权限
('device:view', '设备查看', '查看设备列表和状态', 'menu'),
('device:control', '设备控制', '控制设备开关', 'button'),
-- 故障管理权限
('fault:view', '故障查看', '查看故障列表和详情', 'menu'),
('fault:handle', '故障处理', '处理故障报告', 'button'),
-- 数据分析权限
('data:view', '数据分析', '查看数据分析报表', 'menu');

-- 为管理员角色分配所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `permission`;

-- 为普通用户角色分配基础权限
INSERT INTO `role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `permission` 
WHERE `permission_code` IN ('reservation:view', 'reservation:add', 'reservation:edit', 'device:view', 'fault:view');

-- ========================================
-- 5. 创建索引优化查询性能
-- ========================================

-- 预约时间冲突检测索引
CREATE INDEX `idx_reservation_conflict` ON `meeting_reservation` (`room_id`, `start_time`, `end_time`, `status`);

-- 用户预约时间冲突检测索引
CREATE INDEX `idx_user_reservation_conflict` ON `meeting_reservation` (`user_id`, `start_time`, `end_time`, `status`);

-- 设备状态查询索引
CREATE INDEX `idx_device_status` ON `smart_device` (`room_id`, `online`, `status`);

-- 故障处理状态索引
CREATE INDEX `idx_fault_status` ON `fault_report` (`status`, `urgency_level`, `create_time`);

-- 通知读取状态索引
CREATE INDEX `idx_notification_status` ON `user_notification` (`user_id`, `status`, `create_time`);

-- ========================================
-- 初始化完成
-- ========================================

SELECT '数据库初始化完成！' AS message;
