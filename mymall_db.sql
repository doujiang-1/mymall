-- ============================================
-- Mymall 商城数据库 - 完整建库建表脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS mymall_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mymall_db;

-- ============================================
-- 1. 用户模块 (ums = User Management System)
-- ============================================

-- 用户表
DROP TABLE IF EXISTS ums_user;
CREATE TABLE ums_user (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(64) NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(64) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
    birthday DATE COMMENT '生日',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER-普通用户 ADMIN-管理员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(64) COMMENT '最后登录IP',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态：0-未删除 1-已删除',
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    UNIQUE KEY uk_email (email),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 用户地址表
DROP TABLE IF EXISTS ums_address;
CREATE TABLE ums_address (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    recipient_name VARCHAR(64) NOT NULL COMMENT '收货人姓名',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    province VARCHAR(64) NOT NULL COMMENT '省',
    city VARCHAR(64) NOT NULL COMMENT '市',
    district VARCHAR(64) NOT NULL COMMENT '区/县',
    detail_address VARCHAR(255) NOT NULL COMMENT '详细地址',
    postal_code VARCHAR(20) COMMENT '邮政编码',
    is_default TINYINT NOT NULL DEFAULT 0 COMMENT '是否默认：0-否 1-是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_user_id (user_id),
    KEY idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ============================================
-- 2. 商品模块 (pms = Product Management System)
-- ============================================

-- 品牌表
DROP TABLE IF EXISTS pms_brand;
CREATE TABLE pms_brand (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '品牌ID',
    name VARCHAR(64) NOT NULL COMMENT '品牌名称',
    first_letter VARCHAR(10) COMMENT '品牌首字母',
    logo VARCHAR(255) COMMENT '品牌logo',
    brand_story TEXT COMMENT '品牌故事',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_status (status),
    KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- 商品分类表
DROP TABLE IF EXISTS pms_category;
CREATE TABLE pms_category (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    parent_id BIGINT NOT NULL DEFAULT 0 COMMENT '父分类ID',
    name VARCHAR(64) NOT NULL COMMENT '分类名称',
    level TINYINT NOT NULL DEFAULT 1 COMMENT '层级',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序',
    icon VARCHAR(255) COMMENT '图标',
    description VARCHAR(500) COMMENT '描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_parent_id (parent_id),
    KEY idx_level (level),
    KEY idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
DROP TABLE IF EXISTS pms_product;
CREATE TABLE pms_product (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID',
    brand_id BIGINT COMMENT '品牌ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    product_sn VARCHAR(64) NOT NULL COMMENT '商品编号',
    name VARCHAR(255) NOT NULL COMMENT '商品名称',
    sub_title VARCHAR(255) COMMENT '副标题',
    description TEXT COMMENT '商品详细描述',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10, 2) COMMENT '原价',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    stock_alert INT NOT NULL DEFAULT 10 COMMENT '库存预警值',
    unit VARCHAR(20) DEFAULT '件' COMMENT '单位',
    pic VARCHAR(255) COMMENT '商品主图',
    pics TEXT COMMENT '商品图片（JSON数组）',
    sale INT NOT NULL DEFAULT 0 COMMENT '销量',
    keywords VARCHAR(255) COMMENT '关键词',
    tags VARCHAR(255) COMMENT '标签',
    status VARCHAR(2) NOT NULL DEFAULT '1' COMMENT '商品状态：0-下架 1-上架 2-待审核',
    review_count INT NOT NULL DEFAULT 0 COMMENT '评论数',
    star_count INT NOT NULL DEFAULT 0 COMMENT '好评数',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    UNIQUE KEY uk_product_sn (product_sn),
    KEY idx_brand_id (brand_id),
    KEY idx_category_id (category_id),
    KEY idx_status (status),
    KEY idx_sale (sale),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品属性表
DROP TABLE IF EXISTS pms_product_attr;
CREATE TABLE pms_product_attr (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '属性ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    attr_name VARCHAR(64) NOT NULL COMMENT '属性名称',
    attr_value TEXT COMMENT '属性值',
    attr_type TINYINT NOT NULL DEFAULT 0 COMMENT '属性类型：0-销售属性 1-基本属性',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_product_id (product_id),
    KEY idx_attr_type (attr_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品属性表';

-- SKU库存表
DROP TABLE IF EXISTS pms_sku;
CREATE TABLE pms_sku (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT 'SKU ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_code VARCHAR(64) NOT NULL COMMENT 'SKU编码',
    name VARCHAR(255) NOT NULL COMMENT 'SKU名称',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    stock INT NOT NULL DEFAULT 0 COMMENT '库存',
    locked_stock INT NOT NULL DEFAULT 0 COMMENT '锁定库存',
    spec_items TEXT COMMENT '规格属性（JSON）',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-停用 1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    UNIQUE KEY uk_sku_code (sku_code),
    KEY idx_product_id (product_id),
    KEY idx_stock (stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU库存表';

-- ============================================
-- 3. 订单模块 (oms = Order Management System)
-- ============================================

-- 订单表
DROP TABLE IF EXISTS oms_order;
CREATE TABLE oms_order (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    order_sn VARCHAR(64) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(64) COMMENT '用户名',
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    pay_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '应付金额',
    freight_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '运费金额',
    coupon_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '优惠券金额',
    address_id BIGINT COMMENT '收货地址ID',
    recipient_name VARCHAR(64) COMMENT '收货人姓名',
    recipient_phone VARCHAR(20) COMMENT '联系电话',
    recipient_address VARCHAR(255) COMMENT '收货地址',
    status INT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待支付 1-已支付 2-待发货 3-已发货 4-待收货 5-已完成 6-已取消 7-待退款 8-已退款',
    pay_type INT COMMENT '支付方式：0-未支付 1-支付宝 2-微信 3-银行卡',
    pay_time DATETIME COMMENT '支付时间',
    delivery_time DATETIME COMMENT '发货时间',
    receive_time DATETIME COMMENT '收货时间',
    finish_time DATETIME COMMENT '完成时间',
    cancel_time DATETIME COMMENT '取消时间',
    cancel_reason VARCHAR(255) COMMENT '取消原因',
    note VARCHAR(500) COMMENT '订单备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    UNIQUE KEY uk_order_sn (order_sn),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time),
    KEY idx_pay_time (pay_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品表
DROP TABLE IF EXISTS oms_order_item;
CREATE TABLE oms_order_item (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '订单项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_sn VARCHAR(64) NOT NULL COMMENT '订单编号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(255) NOT NULL COMMENT '商品名称',
    product_pic VARCHAR(255) COMMENT '商品图片',
    sku_id BIGINT COMMENT 'SKU ID',
    sku_name VARCHAR(255) COMMENT 'SKU名称',
    price DECIMAL(10, 2) NOT NULL COMMENT '商品单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    subtotal DECIMAL(10, 2) NOT NULL COMMENT '小计金额',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id),
    KEY idx_sku_id (sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- 支付记录表
DROP TABLE IF EXISTS oms_payment;
CREATE TABLE oms_payment (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '支付ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_sn VARCHAR(64) NOT NULL COMMENT '订单编号',
    pay_sn VARCHAR(64) COMMENT '支付流水号',
    pay_type INT NOT NULL COMMENT '支付方式：1-支付宝 2-微信 3-银行卡',
    pay_amount DECIMAL(10, 2) NOT NULL COMMENT '支付金额',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付 1-支付成功 2-支付失败 3-已退款',
    pay_time DATETIME COMMENT '支付时间',
    callback_time DATETIME COMMENT '回调时间',
    callback_content TEXT COMMENT '回调内容',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_order_id (order_id),
    KEY idx_pay_sn (pay_sn),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ============================================
-- 4. 购物车模块 (cms = Cart Management System)
-- ============================================

-- 购物车表
DROP TABLE IF EXISTS cms_cart;
CREATE TABLE cms_cart (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(64) COMMENT '用户名',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    sku_id BIGINT COMMENT 'SKU ID',
    product_name VARCHAR(255) NOT NULL COMMENT '商品名称',
    product_pic VARCHAR(255) COMMENT '商品图片',
    price DECIMAL(10, 2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    spec_items TEXT COMMENT '规格属性（JSON）',
    checked TINYINT NOT NULL DEFAULT 1 COMMENT '选中状态：0-未选中 1-选中',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id),
    KEY idx_sku_id (sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ============================================
-- 5. 营销模块 (sms = Sales/Marketing System)
-- ============================================

-- 优惠券表
DROP TABLE IF EXISTS sms_coupon;
CREATE TABLE sms_coupon (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '优惠券ID',
    name VARCHAR(64) NOT NULL COMMENT '优惠券名称',
    code VARCHAR(32) COMMENT '优惠券码',
    type INT NOT NULL DEFAULT 1 COMMENT '类型：1-满减券 2-折扣券 3-无门槛券',
    min_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00 COMMENT '使用门槛：最低消费金额',
    discount_amount DECIMAL(10, 2) COMMENT '减免金额',
    discount_rate DECIMAL(5, 2) COMMENT '折扣率',
    max_discount DECIMAL(10, 2) COMMENT '最高减免金额',
    total_count INT NOT NULL DEFAULT 0 COMMENT '发放总数',
    remain_count INT NOT NULL DEFAULT 0 COMMENT '剩余数量',
    per_limit INT NOT NULL DEFAULT 1 COMMENT '每人限领数量',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    use_time DATETIME COMMENT '使用时间限制',
    use_type INT NOT NULL DEFAULT 0 COMMENT '使用类型：0-全场通用 1-指定分类 2-指定商品',
    use_range_json TEXT COMMENT '使用范围（JSON）',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-未发布 1-已发布 2-已作废',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_status (status),
    KEY idx_start_time (start_time),
    KEY idx_end_time (end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券表
DROP TABLE IF EXISTS sms_coupon_user;
CREATE TABLE sms_coupon_user (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '用户优惠券ID',
    coupon_id BIGINT NOT NULL COMMENT '优惠券ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    username VARCHAR(64) COMMENT '用户名',
    coupon_code VARCHAR(32) NOT NULL COMMENT '优惠券码',
    order_id BIGINT COMMENT '使用的订单ID',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-未使用 1-已使用 2-已过期',
    receive_time DATETIME NOT NULL COMMENT '领取时间',
    use_time DATETIME COMMENT '使用时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除状态',
    KEY idx_coupon_id (coupon_id),
    KEY idx_user_id (user_id),
    KEY idx_status (status),
    KEY idx_receive_time (receive_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入管理员用户（密码：123456）
INSERT INTO ums_user (username, password, nickname, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7.u7GN0CWv0Ukeq1gH/0wK9k9.Jn0.T9Zr1fCgqB8vK6u', '管理员', 'ADMIN', 1),
('testuser', '$2a$10$N.zmdr9k7.u7GN0CWv0Ukeq1gH/0wK9k9.Jn0.T9Zr1fCgqB8vK6u', '测试用户', 'USER', 1);

-- 插入品牌数据
INSERT INTO pms_brand (name, first_letter, logo, status) VALUES
('苹果', 'A', 'https://example.com/apple.png', 1),
('华为', 'H', 'https://example.com/huawei.png', 1),
('小米', 'X', 'https://example.com/xiaomi.png', 1),
('三星', 'S', 'https://example.com/samsung.png', 1),
('联想', 'L', 'https://example.com/lenovo.png', 1);

-- 插入分类数据
INSERT INTO pms_category (parent_id, name, level, sort, status) VALUES
(0, '数码电子', 1, 1, 1),
(0, '服装', 1, 2, 1),
(0, '食品', 1, 3, 1),
(1, '手机', 2, 1, 1),
(1, '电脑', 2, 2, 1),
(1, '耳机', 2, 3, 1);

-- 插入商品数据
INSERT INTO pms_product (brand_id, category_id, product_sn, name, sub_title, price, original_price, stock, pic, status) VALUES
(1, 4, 'IPHONE15-001', 'iPhone 15', '苹果旗舰手机', 5999.00, 6999.00, 100, 'https://example.com/iphone15.jpg', '1'),
(1, 5, 'MACBOOK-001', 'MacBook Pro 14英寸', '专业创作笔记本', 16999.00, 19999.00, 50, 'https://example.com/macbook.jpg', '1'),
(2, 4, 'MATE60-001', '华为Mate 60 Pro', '麒麟芯片回归', 6999.00, 7999.00, 80, 'https://example.com/mate60.jpg', '1'),
(3, 6, 'AIRPODS-001', '小米蓝牙耳机', '高性价比耳机', 199.00, 299.00, 200, 'https://example.com/airpods.jpg', '1'),
(5, 5, 'THINKPAD-001', 'ThinkPad X1 Carbon', '商务轻薄本', 12999.00, 14999.00, 30, 'https://example.com/thinkpad.jpg', '1');
