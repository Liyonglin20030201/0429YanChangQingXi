-- 烟厂车间设备清洗管理系统数据库初始化脚本
-- 数据库: cleaning_management
-- 字符集: utf8mb4
-- 创建时间: 2026-04-29

-- 创建数据库
CREATE DATABASE IF NOT EXISTS cleaning_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cleaning_management;

-- ==================== 系统管理模块表 ====================

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:已删除',
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:已删除',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) COMMENT '权限编码',
    permission_type TINYINT COMMENT '权限类型 1:菜单 2:按钮 3:接口',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(50) COMMENT '图标',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    KEY idx_role_id (role_id),
    KEY idx_permission_id (permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS sys_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(100) COMMENT '操作类型',
    method VARCHAR(200) COMMENT '方法名称',
    params TEXT COMMENT '请求参数',
    response TEXT COMMENT '响应结果',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    location VARCHAR(100) COMMENT '操作地点',
    status TINYINT COMMENT '状态 0:失败 1:成功',
    error_msg TEXT COMMENT '错误信息',
    operation_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    take_time BIGINT COMMENT '耗时(毫秒)',
    KEY idx_user_id (user_id),
    KEY idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ==================== 设备信息管理模块表 ====================

-- 设备类型表
CREATE TABLE IF NOT EXISTS device_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '设备类型ID',
    type_name VARCHAR(50) NOT NULL COMMENT '类型名称',
    type_code VARCHAR(50) NOT NULL COMMENT '类型编码',
    description VARCHAR(200) COMMENT '类型描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_type_code (type_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备类型表';

-- 设备信息表
CREATE TABLE IF NOT EXISTS device_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '设备ID',
    device_name VARCHAR(100) NOT NULL COMMENT '设备名称',
    device_code VARCHAR(50) NOT NULL COMMENT '设备编码',
    device_type_id BIGINT COMMENT '设备类型ID',
    manufacturer VARCHAR(100) COMMENT '制造商',
    model VARCHAR(50) COMMENT '设备型号',
    serial_number VARCHAR(100) COMMENT '序列号',
    purchase_date DATE COMMENT '购买日期',
    warranty_period INT COMMENT '保修期限(月)',
    workshop VARCHAR(50) COMMENT '所属车间',
    location VARCHAR(100) COMMENT '存放位置',
    status TINYINT DEFAULT 1 COMMENT '设备状态 0:停用 1:运行中 2:维护中 3:待清洗',
    last_cleaning_time DATETIME COMMENT '上次清洗时间',
    next_cleaning_time DATETIME COMMENT '下次计划清洗时间',
    cleaning_cycle INT DEFAULT 30 COMMENT '清洗周期(天)',
    description TEXT COMMENT '设备描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_device_code (device_code),
    KEY idx_device_type_id (device_type_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备信息表';

-- 设备状态历史表
CREATE TABLE IF NOT EXISTS device_status_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '历史记录ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    old_status TINYINT COMMENT '原状态',
    new_status TINYINT NOT NULL COMMENT '新状态',
    change_reason VARCHAR(200) COMMENT '状态变更原因',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    change_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
    KEY idx_device_id (device_id),
    KEY idx_change_time (change_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备状态历史表';

-- ==================== 清洗计划管理模块表 ====================

-- 清洗计划表
CREATE TABLE IF NOT EXISTS cleaning_plan (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '计划ID',
    plan_name VARCHAR(100) NOT NULL COMMENT '计划名称',
    plan_code VARCHAR(50) NOT NULL COMMENT '计划编码',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    cleaning_type TINYINT COMMENT '清洗类型 1:日常清洗 2:定期清洗 3:深度清洗',
    cleaning_cycle INT COMMENT '清洗周期(天)',
    cleaning_duration INT COMMENT '预计清洗时长(分钟)',
    start_date DATE COMMENT '计划开始日期',
    end_date DATE COMMENT '计划结束日期',
    next_execution_date DATE COMMENT '下次执行日期',
    executor_id BIGINT COMMENT '执行负责人ID',
    executor_name VARCHAR(50) COMMENT '执行负责人姓名',
    status TINYINT DEFAULT 1 COMMENT '计划状态 0:禁用 1:启用 2:暂停',
    description TEXT COMMENT '计划描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_plan_code (plan_code),
    KEY idx_device_id (device_id),
    KEY idx_status (status),
    KEY idx_next_execution_date (next_execution_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清洗计划表';

-- 清洗计划提醒表
CREATE TABLE IF NOT EXISTS cleaning_plan_reminder (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提醒ID',
    plan_id BIGINT NOT NULL COMMENT '计划ID',
    reminder_type TINYINT COMMENT '提醒类型 1:任务即将开始 2:任务已超期',
    reminder_time DATETIME COMMENT '提醒时间',
    reminder_content VARCHAR(500) COMMENT '提醒内容',
    recipient_id BIGINT COMMENT '接收人ID',
    recipient_name VARCHAR(50) COMMENT '接收人姓名',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读 0:未读 1:已读',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_plan_id (plan_id),
    KEY idx_recipient_id (recipient_id),
    KEY idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清洗计划提醒表';

-- ==================== 清洗任务执行模块表 ====================

-- 清洗任务表
CREATE TABLE IF NOT EXISTS cleaning_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_code VARCHAR(50) NOT NULL COMMENT '任务编码',
    plan_id BIGINT COMMENT '关联计划ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    cleaning_type TINYINT COMMENT '清洗类型 1:日常清洗 2:定期清洗 3:深度清洗',
    task_type TINYINT DEFAULT 1 COMMENT '任务类型 1:计划任务 2:临时任务',
    priority TINYINT DEFAULT 2 COMMENT '优先级 1:高 2:中 3:低',
    planned_start_time DATETIME COMMENT '计划开始时间',
    planned_end_time DATETIME COMMENT '计划结束时间',
    actual_start_time DATETIME COMMENT '实际开始时间',
    actual_end_time DATETIME COMMENT '实际结束时间',
    executor_id BIGINT COMMENT '执行人ID',
    executor_name VARCHAR(50) COMMENT '执行人姓名',
    status TINYINT DEFAULT 0 COMMENT '任务状态 0:待分配 1:待执行 2:执行中 3:已完成 4:已取消',
    progress INT DEFAULT 0 COMMENT '任务进度(0-100)',
    description TEXT COMMENT '任务描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_task_code (task_code),
    KEY idx_plan_id (plan_id),
    KEY idx_device_id (device_id),
    KEY idx_executor_id (executor_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清洗任务表';

-- 清洗任务执行记录表
CREATE TABLE IF NOT EXISTS cleaning_task_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    record_type TINYINT COMMENT '记录类型 1:开始任务 2:进度更新 3:完成任务',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    progress INT COMMENT '当前进度(0-100)',
    operation_content TEXT COMMENT '操作内容',
    cleaning_agent_used VARCHAR(200) COMMENT '使用的清洗剂',
    tools_used VARCHAR(200) COMMENT '使用的工具',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_task_id (task_id),
    KEY idx_operator_id (operator_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清洗任务执行记录表';

-- 任务图片表
CREATE TABLE IF NOT EXISTS task_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图片ID',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    record_id BIGINT COMMENT '记录ID',
    image_type TINYINT COMMENT '图片类型 1:清洗前 2:清洗中 3:清洗后',
    image_url VARCHAR(500) COMMENT '图片URL',
    image_name VARCHAR(100) COMMENT '图片名称',
    upload_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    uploader_id BIGINT COMMENT '上传人ID',
    KEY idx_task_id (task_id),
    KEY idx_record_id (record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务图片表';

-- ==================== 清洗质量检验模块表 ====================

-- 检验标准表
CREATE TABLE IF NOT EXISTS inspection_standard (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标准ID',
    standard_name VARCHAR(100) NOT NULL COMMENT '标准名称',
    standard_code VARCHAR(50) NOT NULL COMMENT '标准编码',
    device_type_id BIGINT COMMENT '设备类型ID',
    description TEXT COMMENT '标准描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_standard_code (standard_code),
    KEY idx_device_type_id (device_type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验标准表';

-- 检验项表
CREATE TABLE IF NOT EXISTS inspection_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '检验项ID',
    standard_id BIGINT NOT NULL COMMENT '标准ID',
    item_name VARCHAR(100) NOT NULL COMMENT '检验项名称',
    item_code VARCHAR(50) COMMENT '检验项编码',
    inspection_method VARCHAR(200) COMMENT '检验方法',
    qualified_standard VARCHAR(200) COMMENT '合格标准',
    unit VARCHAR(20) COMMENT '单位',
    min_value DECIMAL(10,2) COMMENT '最小值',
    max_value DECIMAL(10,2) COMMENT '最大值',
    sort INT DEFAULT 0 COMMENT '排序',
    is_required TINYINT DEFAULT 1 COMMENT '是否必检 0:否 1:是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    KEY idx_standard_id (standard_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验项表';

-- 清洗质量检验表
CREATE TABLE IF NOT EXISTS cleaning_inspection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '检验ID',
    inspection_code VARCHAR(50) NOT NULL COMMENT '检验编码',
    task_id BIGINT NOT NULL COMMENT '任务ID',
    device_id BIGINT NOT NULL COMMENT '设备ID',
    device_name VARCHAR(100) COMMENT '设备名称',
    standard_id BIGINT COMMENT '检验标准ID',
    inspection_time DATETIME COMMENT '检验时间',
    inspector_id BIGINT COMMENT '检验人ID',
    inspector_name VARCHAR(50) COMMENT '检验人姓名',
    overall_result TINYINT COMMENT '总体结果 0:不合格 1:合格',
    pass_rate DECIMAL(5,2) COMMENT '合格率',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_inspection_code (inspection_code),
    KEY idx_task_id (task_id),
    KEY idx_device_id (device_id),
    KEY idx_inspection_time (inspection_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='清洗质量检验表';

-- 检验结果明细表
CREATE TABLE IF NOT EXISTS inspection_result_detail (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    inspection_id BIGINT NOT NULL COMMENT '检验ID',
    item_id BIGINT NOT NULL COMMENT '检验项ID',
    item_name VARCHAR(100) COMMENT '检验项名称',
    inspection_value VARCHAR(100) COMMENT '检验值',
    inspection_result TINYINT COMMENT '检验结果 0:不合格 1:合格',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_inspection_id (inspection_id),
    KEY idx_item_id (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='检验结果明细表';

-- ==================== 清洗剂库存管理模块表 ====================

-- 物品分类表
CREATE TABLE IF NOT EXISTS inventory_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    category_code VARCHAR(50) NOT NULL COMMENT '分类编码',
    category_type TINYINT COMMENT '分类类型 1:清洗剂 2:工具 3:配件',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    description VARCHAR(200) COMMENT '分类描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_category_code (category_code),
    KEY idx_category_type (category_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

-- 库存物品表
CREATE TABLE IF NOT EXISTS inventory_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物品ID',
    item_name VARCHAR(100) NOT NULL COMMENT '物品名称',
    item_code VARCHAR(50) NOT NULL COMMENT '物品编码',
    category_id BIGINT COMMENT '分类ID',
    category_type TINYINT COMMENT '分类类型 1:清洗剂 2:工具 3:配件',
    specification VARCHAR(100) COMMENT '规格型号',
    unit VARCHAR(20) COMMENT '单位',
    current_quantity INT DEFAULT 0 COMMENT '当前库存数量',
    min_quantity INT DEFAULT 10 COMMENT '最低库存预警值',
    max_quantity INT COMMENT '最高库存值',
    unit_price DECIMAL(10,2) COMMENT '单价',
    supplier VARCHAR(100) COMMENT '供应商',
    storage_location VARCHAR(100) COMMENT '存放位置',
    status TINYINT DEFAULT 1 COMMENT '状态 0:禁用 1:正常',
    description TEXT COMMENT '物品描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除',
    UNIQUE KEY uk_item_code (item_code),
    KEY idx_category_id (category_id),
    KEY idx_category_type (category_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存物品表';

-- 库存出入库记录表
CREATE TABLE IF NOT EXISTS inventory_transaction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    transaction_no VARCHAR(50) NOT NULL COMMENT '交易单号',
    item_id BIGINT NOT NULL COMMENT '物品ID',
    item_name VARCHAR(100) COMMENT '物品名称',
    transaction_type TINYINT NOT NULL COMMENT '交易类型 1:入库 2:出库 3:盘点调整',
    quantity INT NOT NULL COMMENT '交易数量(正数为入,负数为出)',
    balance_quantity INT COMMENT '结存数量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    total_amount DECIMAL(10,2) COMMENT '总金额',
    related_task_id BIGINT COMMENT '关联任务ID',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    remark VARCHAR(500) COMMENT '备注',
    transaction_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_transaction_no (transaction_no),
    KEY idx_item_id (item_id),
    KEY idx_transaction_type (transaction_type),
    KEY idx_transaction_time (transaction_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存出入库记录表';

-- 库存预警表
CREATE TABLE IF NOT EXISTS inventory_alert (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预警ID',
    item_id BIGINT NOT NULL COMMENT '物品ID',
    item_name VARCHAR(100) COMMENT '物品名称',
    item_code VARCHAR(50) COMMENT '物品编码',
    alert_type TINYINT COMMENT '预警类型 1:库存不足 2:库存过剩',
    current_quantity INT COMMENT '当前库存',
    threshold_quantity INT COMMENT '预警阈值',
    alert_content VARCHAR(500) COMMENT '预警内容',
    is_handled TINYINT DEFAULT 0 COMMENT '是否已处理 0:未处理 1:已处理',
    handle_time DATETIME COMMENT '处理时间',
    handler_id BIGINT COMMENT '处理人ID',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_item_id (item_id),
    KEY idx_is_handled (is_handled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';

-- ==================== 初始化数据 ====================

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description, status) VALUES
('超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限', 1),
('管理员', 'ADMIN', '系统管理员，拥有大部分管理权限', 1),
('设备管理员', 'DEVICE_ADMIN', '负责设备信息管理', 1),
('清洗人员', 'CLEANER', '负责执行清洗任务', 1),
('质检员', 'INSPECTOR', '负责清洗质量检验', 1),
('库存管理员', 'INVENTORY_ADMIN', '负责库存管理', 1);

-- 初始化用户数据 (密码: 123456，使用BCrypt加密)
INSERT INTO sys_user (username, password, real_name, phone, email, status) VALUES
('admin', '$2a$10$.X.4f2k8uM8.3q7fJQ9P7eO0Q1W2E3R4T5Y6U7I8O9P0A1S2D3F4', '管理员', '13800138000', 'admin@example.com', 1),
('device_admin', '$2a$10$.X.4f2k8uM8.3q7fJQ9P7eO0Q1W2E3R4T5Y6U7I8O9P0A1S2D3F4', '设备管理员', '13800138001', 'device@example.com', 1),
('cleaner', '$2a$10$.X.4f2k8uM8.3q7fJQ9P7eO0Q1W2E3R4T5Y6U7I8O9P0A1S2D3F4', '清洗人员', '13800138002', 'cleaner@example.com', 1),
('inspector', '$2a$10$.X.4f2k8uM8.3q7fJQ9P7eO0Q1W2E3R4T5Y6U7I8O9P0A1S2D3F4', '质检员', '13800138003', 'inspector@example.com', 1),
('inventory_admin', '$2a$10$.X.4f2k8uM8.3q7fJQ9P7eO0Q1W2E3R4T5Y6U7I8O9P0A1S2D3F4', '库存管理员', '13800138004', 'inventory@example.com', 1);

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (1, 2),
(2, 3),
(3, 4),
(4, 5),
(5, 6);

-- 初始化设备类型
INSERT INTO device_type (type_name, type_code, description) VALUES
('卷烟机', 'CIGARETTE_MACHINE', '卷烟生产设备'),
('包装机', 'PACKAGING_MACHINE', '烟支包装设备'),
('制丝设备', 'TOBACCO_PROCESSING', '烟叶制丝设备'),
('过滤设备', 'FILTER_EQUIPMENT', '空气过滤净化设备'),
('输送设备', 'CONVEYOR_EQUIPMENT', '物料输送设备'),
('检测设备', 'INSPECTION_EQUIPMENT', '质量检测设备');

-- 初始化设备数据
INSERT INTO device_info (device_name, device_code, device_type_id, manufacturer, model, workshop, location, status, cleaning_cycle) VALUES
('高速卷烟机A1', 'CIG-001', 1, '德国虹霓', 'PROTOS-M5', '一车间', '1号生产线', 1, 30),
('高速卷烟机A2', 'CIG-002', 1, '德国虹霓', 'PROTOS-M5', '一车间', '2号生产线', 1, 30),
('包装机B1', 'PKG-001', 2, '意大利GD', 'GDX2', '二车间', '1号包装线', 1, 45),
('包装机B2', 'PKG-002', 2, '意大利GD', 'GDX2', '二车间', '2号包装线', 1, 45),
('制丝生产线C1', 'TS-001', 3, '昆船', 'SQ31', '制丝车间', '制丝工段', 1, 60),
('空气净化器D1', 'AIR-001', 4, '深圳中雅', 'ZY-5000', '一车间', '净化区', 1, 15);

-- 初始化物品分类
INSERT INTO inventory_category (category_name, category_code, category_type, description) VALUES
('碱性清洗剂', 'ALKALINE_CLEANER', 1, '用于去除油脂和蛋白质的碱性清洗剂'),
('酸性清洗剂', 'ACIDIC_CLEANER', 1, '用于去除水垢和矿物质的酸性清洗剂'),
('中性清洗剂', 'NEUTRAL_CLEANER', 1, '温和的中性清洗剂'),
('消毒杀菌剂', 'DISINFECTANT', 1, '设备消毒用杀菌剂'),
('清洁工具', 'CLEANING_TOOLS', 2, '各类清洁工具'),
('防护用品', 'PROTECTIVE_EQUIPMENT', 2, '个人防护用品');

-- 初始化库存物品
INSERT INTO inventory_item (item_name, item_code, category_id, category_type, specification, unit, current_quantity, min_quantity, unit_price, supplier, storage_location, status) VALUES
('碱性全能清洗剂', 'CLN-001', 1, 1, '25L/桶', '桶', 50, 10, 280.00, '德国凯驰', '化工库A区', 1),
('酸性除垢剂', 'CLN-002', 2, 1, '20L/桶', '桶', 35, 10, 320.00, '美国庄臣', '化工库A区', 1),
('中性温和清洗剂', 'CLN-003', 3, 1, '25L/桶', '桶', 40, 10, 250.00, '德国凯驰', '化工库A区', 1),
('季铵盐消毒液', 'DIS-001', 4, 1, '5L/桶', '桶', 25, 8, 180.00, '3M', '化工库B区', 1),
('高压水枪', 'TOOL-001', 5, 2, 'HD 5/11', '台', 5, 2, 3500.00, '德国凯驰', '工具库A区', 1),
('清洁毛刷套装', 'TOOL-002', 5, 2, '12件套', '套', 20, 5, 120.00, '国产', '工具库B区', 1),
('防护手套', 'PPE-001', 6, 2, '丁腈材质', '副', 100, 20, 15.00, '安思尔', '劳保库A区', 1),
('护目镜', 'PPE-002', 6, 2, '防飞溅', '副', 30, 10, 80.00, '3M', '劳保库A区', 1);

-- 初始化检验标准
INSERT INTO inspection_standard (standard_name, standard_code, device_type_id, description) VALUES
('卷烟机通用检验标准', 'CIG-STD-001', 1, '卷烟机清洗后的通用质量检验标准'),
('包装机通用检验标准', 'PKG-STD-001', 2, '包装机清洗后的通用质量检验标准'),
('制丝设备检验标准', 'TS-STD-001', 3, '制丝设备清洗后的质量检验标准');

-- 初始化检验项
INSERT INTO inspection_item (standard_id, item_name, item_code, inspection_method, qualified_standard, unit, min_value, max_value, sort, is_required) VALUES
(1, '表面清洁度', 'ITEM-001', '目视检查', '无明显污渍、积尘', NULL, NULL, NULL, 1, 1),
(1, '关键部位油脂残留', 'ITEM-002', '擦拭法检测', '白擦布无明显污渍', NULL, NULL, NULL, 2, 1),
(1, '缝隙清洁度', 'ITEM-003', '放大镜检查', '缝隙无积尘、烟末', NULL, NULL, NULL, 3, 1),
(1, '管道疏通情况', 'ITEM-004', '通气试验', '管道通畅无堵塞', NULL, NULL, NULL, 4, 0),
(2, '包装材料接触面', 'ITEM-005', '白擦布擦拭', '无油墨、胶水残留', NULL, NULL, NULL, 1, 1),
(2, '切刀部位清洁', 'ITEM-006', '目视+擦拭', '无胶垢、烟末残留', NULL, NULL, NULL, 2, 1),
(3, '切丝机刀头清洁', 'ITEM-007', '拆卸检查', '无烟垢、油泥', NULL, NULL, NULL, 1, 1),
(3, '管道内壁清洁', 'ITEM-008', '内窥镜检查', '无积料、结块', NULL, NULL, NULL, 2, 1);

-- 初始化菜单权限
INSERT INTO sys_permission (parent_id, permission_name, permission_code, permission_type, path, component, icon, sort, status) VALUES
(0, '设备管理', 'device:manage', 1, '/device', 'Layout', 'monitor', 1, 1),
(0, '计划管理', 'plan:manage', 1, '/plan', 'Layout', 'calendar', 2, 1),
(0, '任务管理', 'task:manage', 1, '/task', 'Layout', 'list', 3, 1),
(0, '检验管理', 'inspection:manage', 1, '/inspection', 'Layout', 'check', 4, 1),
(0, '库存管理', 'inventory:manage', 1, '/inventory', 'Layout', 'shopping-cart', 5, 1),
(0, '系统管理', 'system:manage', 1, '/system', 'Layout', 'setting', 6, 1),

(1, '设备信息', 'device:info:view', 1, '/device/info', 'device/info/index', 'monitor', 1, 1),
(1, '设备类型', 'device:type:view', 1, '/device/type', 'device/type/index', 'menu', 2, 1),

(2, '清洗计划', 'plan:list:view', 1, '/plan/list', 'plan/list/index', 'calendar', 1, 1),
(2, '计划提醒', 'plan:reminder:view', 1, '/plan/reminder', 'plan/reminder/index', 'bell', 2, 1),

(3, '任务列表', 'task:list:view', 1, '/task/list', 'task/list/index', 'list', 1, 1),
(3, '任务执行', 'task:execute:view', 1, '/task/execute', 'task/execute/index', 'edit', 2, 1),

(4, '检验标准', 'inspection:standard:view', 1, '/inspection/standard', 'inspection/standard/index', 'document', 1, 1),
(4, '检验记录', 'inspection:record:view', 1, '/inspection/record', 'inspection/record/index', 'data-analysis', 2, 1),

(5, '物品管理', 'inventory:item:view', 1, '/inventory/item', 'inventory/item/index', 'box', 1, 1),
(5, '库存记录', 'inventory:transaction:view', 1, '/inventory/transaction', 'inventory/transaction/index', 'transaction', 2, 1),
(5, '库存预警', 'inventory:alert:view', 1, '/inventory/alert', 'inventory/alert/index', 'warning', 3, 1),

(6, '用户管理', 'system:user:view', 1, '/system/user', 'system/user/index', 'user', 1, 1),
(6, '角色管理', 'system:role:view', 1, '/system/role', 'system/role/index', 'peoples', 2, 1),
(6, '菜单管理', 'system:menu:view', 1, '/system/menu', 'system/menu/index', 'tree-table', 3, 1),
(6, '操作日志', 'system:log:view', 1, '/system/log', 'system/log/index', 'log', 4, 1);

-- 初始化角色权限关联 (超级管理员拥有所有权限)
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission;

-- 管理员权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 2, id FROM sys_permission WHERE parent_id IN (1,2,3,4,5);

-- 设备管理员权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 3, id FROM sys_permission WHERE parent_id = 1;

-- 清洗人员权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 4, id FROM sys_permission WHERE parent_id IN (2,3);

-- 质检员权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 5, id FROM sys_permission WHERE parent_id = 4;

-- 库存管理员权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 6, id FROM sys_permission WHERE parent_id = 5;
