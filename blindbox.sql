-- ============================================
-- 手办盲盒销售系统数据库脚本
-- 数据库：blindbox
-- 字符集：utf8mb4
-- ============================================

DROP DATABASE IF EXISTS blindbox;
CREATE DATABASE blindbox DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE blindbox;

-- ============================================
-- 1. 菜单表
-- ============================================
CREATE TABLE sys_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
  name VARCHAR(50) NOT NULL COMMENT '菜单名称',
  path VARCHAR(200) DEFAULT '' COMMENT '路由路径',
  component VARCHAR(200) DEFAULT '' COMMENT '组件路径',
  icon VARCHAR(100) DEFAULT '' COMMENT '菜单图标',
  sort_order INT DEFAULT 0 COMMENT '排序号',
  parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID，0为顶级菜单',
  hidden TINYINT DEFAULT 0 COMMENT '是否隐藏：0-显示，1-隐藏',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统菜单表';

-- ============================================
-- 2. 角色表
-- ============================================
CREATE TABLE sys_role (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
  role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
  role_key VARCHAR(50) NOT NULL COMMENT '角色标识',
  description VARCHAR(200) DEFAULT '' COMMENT '角色描述',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统角色表';

-- ============================================
-- 3. 角色-菜单关联表
-- ============================================
CREATE TABLE sys_role_menu (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  role_id BIGINT NOT NULL COMMENT '角色ID',
  menu_id BIGINT NOT NULL COMMENT '菜单ID'
) COMMENT '角色菜单关联表';

-- ============================================
-- 4. 用户表
-- ============================================
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(200) NOT NULL COMMENT '密码',
  nickname VARCHAR(50) DEFAULT '' COMMENT '昵称',
  avatar VARCHAR(500) DEFAULT '' COMMENT '头像路径',
  phone VARCHAR(20) DEFAULT '' COMMENT '手机号',
  email VARCHAR(100) DEFAULT '' COMMENT '邮箱',
  balance DECIMAL(10,2) DEFAULT 0.00 COMMENT '账户余额',
  pay_password VARCHAR(6) DEFAULT NULL COMMENT '支付密码（6位数字）',
  role_id BIGINT DEFAULT 2 COMMENT '角色ID：1-管理员，2-普通用户',
  status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统用户表';

-- ============================================
-- 5. 商品分类表
-- ============================================
CREATE TABLE category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  description VARCHAR(200) DEFAULT '' COMMENT '分类描述',
  sort_order INT DEFAULT 0 COMMENT '排序号',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '商品分类表';

-- ============================================
-- 6. 商品表
-- ============================================
CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
  name VARCHAR(100) NOT NULL COMMENT '商品名称',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
  original_price DECIMAL(10,2) DEFAULT 0 COMMENT '原价',
  stock INT DEFAULT 0 COMMENT '库存数量',
  sales INT DEFAULT 0 COMMENT '销量',
  image VARCHAR(500) DEFAULT '' COMMENT '商品主图',
  description TEXT COMMENT '商品描述',
  status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '商品表';

-- ============================================
-- 7. 盲盒系列表
-- ============================================
CREATE TABLE blind_box_series (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '系列ID',
  name VARCHAR(100) NOT NULL COMMENT '系列名称',
  cover VARCHAR(500) DEFAULT '' COMMENT '系列封面图',
  price DECIMAL(10,2) NOT NULL COMMENT '单次抽取价格',
  description TEXT COMMENT '系列描述',
  status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '盲盒系列表';

-- ============================================
-- 8. 盲盒-商品关联表
-- ============================================
CREATE TABLE blind_box_product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
  series_id BIGINT NOT NULL COMMENT '系列ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  probability DECIMAL(5,2) DEFAULT 0 COMMENT '抽中概率（百分比）'
) COMMENT '盲盒商品关联表';

-- ============================================
-- 9. 购物车表
-- ============================================
CREATE TABLE cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  quantity INT DEFAULT 1 COMMENT '数量',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '购物车表';

-- ============================================
-- 10. 收货地址表
-- ============================================
CREATE TABLE address (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  receiver VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  phone VARCHAR(20) NOT NULL COMMENT '联系电话',
  province VARCHAR(50) DEFAULT '' COMMENT '省份',
  city VARCHAR(50) DEFAULT '' COMMENT '城市',
  district VARCHAR(50) DEFAULT '' COMMENT '区县',
  detail VARCHAR(200) NOT NULL COMMENT '详细地址',
  is_default TINYINT DEFAULT 0 COMMENT '是否默认：0-否，1-是',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '收货地址表';

-- ============================================
-- 11. 订单表
-- ============================================
CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
  order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
  status TINYINT DEFAULT 0 COMMENT '订单状态：0-待付款，1-已付款，2-已发货，3-已完成，4-已取消',
  receiver VARCHAR(50) DEFAULT '' COMMENT '收货人',
  phone VARCHAR(20) DEFAULT '' COMMENT '联系电话',
  address VARCHAR(500) DEFAULT '' COMMENT '收货地址',
  remark VARCHAR(200) DEFAULT '' COMMENT '订单备注',
  pay_method VARCHAR(20) DEFAULT NULL COMMENT '支付方式（balance/wechat/alipay）',
  express_company VARCHAR(50) DEFAULT NULL COMMENT '快递公司',
  express_no VARCHAR(50) DEFAULT NULL COMMENT '快递单号',
  pay_time DATETIME DEFAULT NULL COMMENT '支付时间',
  deliver_time DATETIME DEFAULT NULL COMMENT '发货时间',
  finish_time DATETIME DEFAULT NULL COMMENT '完成时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '订单表';

-- ============================================
-- 12. 订单详情表
-- ============================================
CREATE TABLE order_detail (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '详情ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  product_id BIGINT NOT NULL COMMENT '商品ID',
  product_name VARCHAR(100) DEFAULT '' COMMENT '商品名称',
  product_image VARCHAR(500) DEFAULT '' COMMENT '商品图片',
  price DECIMAL(10,2) NOT NULL COMMENT '商品价格',
  quantity INT DEFAULT 1 COMMENT '购买数量',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) COMMENT '订单详情表';

-- ============================================
-- 13. 公告表
-- ============================================
CREATE TABLE notice (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '公告ID',
  title VARCHAR(200) NOT NULL COMMENT '公告标题',
  content TEXT COMMENT '公告内容',
  status TINYINT DEFAULT 1 COMMENT '状态：0-关闭，1-发布',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '系统公告表';

-- ============================================
-- 初始化菜单数据
-- ============================================
INSERT INTO sys_menu (id, name, path, component, icon, sort_order, parent_id, hidden) VALUES
(1, '首页', '/admin/home', 'admin/Home', 'House', 1, 0, 0),
(2, '系统管理', '', '', 'Setting', 2, 0, 0),
(3, '用户管理', '/admin/user', 'admin/User', 'User', 1, 2, 0),
(4, '角色管理', '/admin/role', 'admin/Role', 'UserFilled', 2, 2, 0),
(5, '菜单管理', '/admin/menu', 'admin/Menu', 'Menu', 3, 2, 1),
(6, '盲盒管理', '', '', 'Present', 3, 0, 0),
(7, '分类管理', '/admin/category', 'admin/Category', 'Files', 1, 6, 0),
(8, '商品列表', '/admin/product', 'admin/Product', 'ShoppingBag', 2, 6, 0),
(10, '盲盒系列', '/admin/blindbox', 'admin/BlindBox', 'Box', 3, 6, 0),
(11, '订单管理', '/admin/order', 'admin/Order', 'Document', 5, 0, 0),
(12, '公告管理', '/admin/notice', 'admin/Notice', 'Bell', 6, 0, 0);

-- ============================================
-- 初始化角色数据
-- ============================================
INSERT INTO sys_role (id, role_name, role_key, description, create_time) VALUES
(1, '管理员', 'admin', '系统管理员，拥有所有权限', '2025-09-20 10:00:00'),
(2, '普通用户', 'user', '普通用户，前台商城使用', '2025-09-20 10:00:00');

-- ============================================
-- 管理员分配所有菜单（菜单管理隐藏但仍分配给管理员）
-- ============================================
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 10), (1, 11), (1, 12);

-- ============================================
-- 初始化用户数据（密码均为123456，明文存储用于演示）
-- 创建时间分散在不同日期，便于图表统计展示
-- ============================================
INSERT INTO sys_user (id, username, password, nickname, phone, email, balance, pay_password, role_id, status, create_time) VALUES
(1, 'admin', '123456', '系统管理员', '13800000001', 'admin@blindbox.com', 0.00, NULL, 1, 1, '2025-09-20 09:00:00'),
(2, 'zhangsan', '123456', '张三', '13800000002', 'zhangsan@qq.com', 5000.00, '123456', 2, 1, '2025-10-05 14:30:00'),
(3, 'lisi', '123456', '李四', '13800000003', 'lisi@qq.com', 3000.00, '123456', 2, 1, '2025-10-12 10:15:00'),
(4, 'wangwu', '123456', '王五', '13800000004', 'wangwu@qq.com', 2000.00, '123456', 2, 1, '2025-11-03 16:45:00'),
(5, 'zhaoliu', '123456', '赵六', '13800000005', 'zhaoliu@qq.com', 1500.00, '123456', 2, 1, '2025-11-18 08:20:00'),
(6, 'sunqi', '123456', '孙七', '13800000006', 'sunqi@qq.com', 1000.00, '123456', 2, 1, '2025-12-01 11:30:00'),
(7, 'zhouba', '123456', '周八', '13800000007', 'zhouba@qq.com', 800.00, '123456', 2, 1, '2025-12-15 13:00:00'),
(8, 'wujiu', '123456', '吴九', '13800000008', 'wujiu@qq.com', 600.00, '123456', 2, 1, '2026-01-05 09:45:00'),
(9, 'zhengshi', '123456', '郑十', '13800000009', 'zhengshi@qq.com', 500.00, '123456', 2, 1, '2026-01-20 15:10:00'),
(10, 'qianxiao', '123456', '钱小', '13800000010', 'qianxiao@qq.com', 400.00, '123456', 2, 1, '2026-02-08 10:30:00'),
(11, 'testuser1', '123456', '测试用户1', '13800000011', 'test1@qq.com', 10000.00, '123456', 2, 1, '2026-03-11 09:20:00'),
(12, 'testuser2', '123456', '测试用户2', '13800000012', 'test2@qq.com', 10000.00, '123456', 2, 1, '2026-03-13 14:50:00'),
(13, 'testuser3', '123456', '测试用户3', '13800000013', 'test3@qq.com', 10000.00, '123456', 2, 1, '2026-03-15 11:30:00');

-- ============================================
-- 商品分类数据
-- ============================================
INSERT INTO category (id, name, description, sort_order, create_time) VALUES
(1, '动漫手办', '日本动漫、国漫等动漫角色手办', 1, '2025-09-25 10:00:00'),
(2, '游戏手办', '热门游戏角色手办', 2, '2025-09-25 10:30:00'),
(3, '影视手办', '电影、电视剧等影视IP手办', 3, '2025-10-01 14:00:00'),
(4, '原创设计', '设计师原创潮玩手办', 4, '2025-10-01 14:30:00'),
(5, '经典收藏', '限量版经典收藏手办', 5, '2025-10-10 09:00:00'),
(6, '可爱萌物', '萌系可爱风格手办', 6, '2025-10-15 11:00:00');

-- ============================================
-- 商品数据
-- ============================================
INSERT INTO product (id, name, category_id, price, original_price, stock, sales, image, description, status, create_time) VALUES
(1, '海贼王路飞手办', 1, 128.00, 168.00, 200, 56, '', '海贼王路飞经典战斗姿势手办，高约18cm，PVC材质', 1, '2025-10-05 10:00:00'),
(2, '火影忍者鸣人手办', 1, 158.00, 198.00, 150, 42, '', '火影忍者鸣人仙人模式手办，高约20cm', 1, '2025-10-08 14:30:00'),
(3, '进击的巨人艾伦手办', 1, 188.00, 238.00, 100, 35, '', '进击的巨人艾伦变身巨人手办，高约25cm', 1, '2025-10-12 09:15:00'),
(4, '原神刻晴手办', 2, 268.00, 328.00, 80, 68, '', '原神角色刻晴Q版手办，附赠专属底座', 1, '2025-10-15 16:00:00'),
(5, '原神甘雨手办', 2, 298.00, 358.00, 60, 75, '', '原神角色甘雨战斗姿态手办，高约22cm', 1, '2025-10-20 11:30:00'),
(6, '王者荣耀貂蝉手办', 2, 198.00, 248.00, 120, 48, '', '王者荣耀貂蝉仲夏夜之梦皮肤手办', 1, '2025-10-25 13:45:00'),
(7, '漫威蜘蛛侠手办', 3, 228.00, 278.00, 90, 55, '', '漫威蜘蛛侠经典红蓝配色手办，可动关节', 1, '2025-11-01 10:20:00'),
(8, '漫威钢铁侠手办', 3, 358.00, 428.00, 50, 40, '', '漫威钢铁侠MK85战甲手办，合金材质', 1, '2025-11-05 15:00:00'),
(9, 'DC蝙蝠侠手办', 3, 248.00, 298.00, 70, 32, '', 'DC蝙蝠侠暗黑骑士手办，高约28cm', 1, '2025-11-10 09:30:00'),
(10, 'DIMOO太空旅行', 4, 69.00, 89.00, 300, 120, '', 'DIMOO太空旅行系列潮玩，设计师限定', 1, '2025-11-15 14:00:00'),
(11, 'MOLLY校园系列', 4, 59.00, 79.00, 250, 98, '', 'MOLLY校园系列盲盒手办，随机款式', 1, '2025-11-20 10:45:00'),
(12, 'SKULLPANDA夜之城', 4, 79.00, 99.00, 180, 88, '', 'SKULLPANDA夜之城系列潮玩手办', 1, '2025-11-25 16:30:00'),
(13, '高达RX-78-2手办', 5, 458.00, 558.00, 30, 25, '', '经典高达RX-78-2收藏级手办，1:100比例', 1, '2025-12-01 10:00:00'),
(14, '圣斗士星矢手办', 5, 388.00, 468.00, 40, 20, '', '圣斗士星矢黄金圣衣手办，限量版', 1, '2025-12-05 14:15:00'),
(15, '龙珠孙悟空手办', 5, 328.00, 398.00, 55, 38, '', '龙珠超级赛亚人孙悟空手办，高约30cm', 1, '2025-12-10 11:00:00'),
(16, 'LINE FRIENDS布朗熊', 6, 49.00, 69.00, 400, 150, '', 'LINE FRIENDS布朗熊Q版手办', 1, '2025-12-15 09:30:00'),
(17, '角落生物猫咪手办', 6, 39.00, 59.00, 350, 130, '', '角落生物系列猫咪手办，超萌造型', 1, '2025-12-20 15:45:00'),
(18, '初音未来手办', 1, 218.00, 268.00, 85, 62, '', '初音未来经典演唱会造型手办', 1, '2026-01-05 10:30:00'),
(19, '明日方舟阿米娅手办', 2, 188.00, 228.00, 95, 45, '', '明日方舟阿米娅精美手办，附赠武器配件', 1, '2026-01-10 14:00:00'),
(20, '哈利波特手办套装', 3, 168.00, 208.00, 110, 58, '', '哈利波特魔法世界Q版手办套装', 1, '2026-01-15 11:20:00');

-- ============================================
-- 盲盒系列数据
-- ============================================
INSERT INTO blind_box_series (id, name, cover, price, description, status, create_time) VALUES
(1, '动漫明星盲盒', '', 69.00, '集合多款热门动漫角色，每次抽取随机获得一款动漫手办', 1, '2025-10-20 10:00:00'),
(2, '游戏英雄盲盒', '', 89.00, '热门游戏角色盲盒系列，包含多款精美游戏手办', 1, '2025-11-01 14:00:00'),
(3, '潮玩设计师盲盒', '', 59.00, '原创设计师系列盲盒，每款都有独特设计', 1, '2025-11-15 09:30:00'),
(4, '经典收藏盲盒', '', 128.00, '经典IP收藏级盲盒，包含限量版手办', 1, '2025-12-01 11:00:00'),
(5, '萌趣生活盲盒', '', 49.00, '可爱萌系手办盲盒，治愈你的每一天', 1, '2025-12-15 15:00:00');

-- ============================================
-- 盲盒-商品关联数据
-- ============================================
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
-- 系列1 动漫明星盲盒（6款）
(1, 1, 20.00), (1, 2, 20.00), (1, 3, 15.00), (1, 18, 20.00), (1, 7, 15.00), (1, 9, 10.00),
-- 系列2 游戏英雄盲盒（6款）
(2, 4, 20.00), (2, 5, 20.00), (2, 6, 20.00), (2, 19, 20.00), (2, 13, 12.00), (2, 14, 8.00),
-- 系列3 潮玩设计师盲盒（6款）
(3, 10, 22.00), (3, 11, 22.00), (3, 12, 22.00), (3, 16, 14.00), (3, 17, 14.00), (3, 20, 6.00),
-- 系列4 经典收藏盲盒（6款）
(4, 13, 18.00), (4, 14, 18.00), (4, 15, 18.00), (4, 8, 18.00), (4, 9, 18.00), (4, 7, 10.00),
-- 系列5 萌趣生活盲盒（6款）
(5, 16, 22.00), (5, 17, 22.00), (5, 20, 18.00), (5, 10, 16.00), (5, 11, 14.00), (5, 18, 8.00);

-- ============================================
-- 收货地址数据
-- ============================================
INSERT INTO address (user_id, receiver, phone, province, city, district, detail, is_default, create_time) VALUES
(2, '张三', '13800000002', '北京市', '北京市', '朝阳区', '三里屯路100号', 1, '2025-10-06 10:00:00'),
(2, '张三', '13800000002', '北京市', '北京市', '海淀区', '中关村大街50号', 0, '2025-10-10 14:30:00'),
(3, '李四', '13800000003', '上海市', '上海市', '浦东新区', '陆家嘴金融中心88号', 1, '2025-10-15 09:00:00'),
(4, '王五', '13800000004', '广东省', '广州市', '天河区', '天河城购物中心旁', 1, '2025-11-05 11:20:00'),
(5, '赵六', '13800000005', '浙江省', '杭州市', '西湖区', '西湖大道200号', 1, '2025-11-20 16:00:00'),
(6, '孙七', '13800000006', '江苏省', '南京市', '玄武区', '中山路150号', 1, '2025-12-03 10:30:00');

-- ============================================
-- 订单数据
-- ============================================
INSERT INTO orders (id, order_no, user_id, total_amount, status, receiver, phone, address, remark, pay_method, express_company, express_no, pay_time, deliver_time, finish_time, create_time) VALUES
(1, 'ORD20251010001', 2, 286.00, 3, '张三', '13800000002', '北京市北京市朝阳区三里屯路100号', '请小心包装', 'balance', '顺丰速运', 'SF1234567890', '2025-10-10 15:05:00', '2025-10-11 09:00:00', '2025-10-15 14:30:00', '2025-10-10 15:00:00'),
(2, 'ORD20251020001', 3, 268.00, 3, '李四', '13800000003', '上海市上海市浦东新区陆家嘴金融中心88号', '', 'balance', '中通快递', 'ZT9876543210', '2025-10-20 10:35:00', '2025-10-21 08:30:00', '2025-10-25 16:00:00', '2025-10-20 10:30:00'),
(3, 'ORD20251105001', 2, 456.00, 3, '张三', '13800000002', '北京市北京市朝阳区三里屯路100号', '生日礼物', 'wechat', '圆通速递', 'YT2023110500001', '2025-11-05 18:10:00', '2025-11-06 09:00:00', '2025-11-10 11:00:00', '2025-11-05 18:00:00'),
(4, 'ORD20251115001', 4, 198.00, 2, '王五', '13800000004', '广东省广州市天河区天河城购物中心旁', '', 'alipay', '韵达快递', 'YD1115001234', '2025-11-15 12:35:00', '2025-11-16 10:00:00', NULL, '2025-11-15 12:30:00'),
(5, 'ORD20251125001', 5, 596.00, 3, '赵六', '13800000005', '浙江省杭州市西湖区西湖大道200号', '送朋友', 'balance', '顺丰速运', 'SF2023112500001', '2025-11-25 14:10:00', '2025-11-26 09:30:00', '2025-11-30 15:00:00', '2025-11-25 14:00:00'),
(6, 'ORD20251201001', 2, 128.00, 3, '张三', '13800000002', '北京市北京市海淀区中关村大街50号', '', 'wechat', '中通快递', 'ZT2023120100001', '2025-12-01 20:05:00', '2025-12-02 08:00:00', '2025-12-06 10:00:00', '2025-12-01 20:00:00'),
(7, 'ORD20251210001', 6, 358.00, 2, '孙七', '13800000006', '江苏省南京市玄武区中山路150号', '加固包装', 'balance', '顺丰速运', 'SF2023121000001', '2025-12-10 16:40:00', '2025-12-11 09:00:00', NULL, '2025-12-10 16:30:00'),
(8, 'ORD20251220001', 3, 138.00, 1, '李四', '13800000003', '上海市上海市浦东新区陆家嘴金融中心88号', '', 'alipay', NULL, NULL, '2025-12-20 09:25:00', NULL, NULL, '2025-12-20 09:20:00'),
(9, 'ORD20260105001', 7, 248.00, 3, '周八', '13800000007', '北京市北京市朝阳区望京SOHO', '', 'balance', '申通快递', 'ST2024010500001', '2026-01-05 11:15:00', '2026-01-06 08:30:00', '2026-01-10 14:00:00', '2026-01-05 11:10:00'),
(10, 'ORD20260110001', 8, 188.00, 1, '吴九', '13800000008', '广东省深圳市南山区科技园', '', 'wechat', NULL, NULL, '2026-01-10 15:40:00', NULL, NULL, '2026-01-10 15:35:00'),
(11, 'ORD20260120001', 2, 328.00, 0, '张三', '13800000002', '北京市北京市朝阳区三里屯路100号', '', NULL, NULL, NULL, NULL, NULL, NULL, '2026-01-20 10:00:00'),
(12, 'ORD20260201001', 9, 456.00, 3, '郑十', '13800000009', '浙江省杭州市滨江区网商路699号', '', 'balance', '圆通速递', 'YT2024020100001', '2026-02-01 13:10:00', '2026-02-02 09:00:00', '2026-02-06 16:00:00', '2026-02-01 13:00:00'),
(13, 'ORD20260210001', 10, 69.00, 4, '钱小', '13800000010', '江苏省苏州市姑苏区观前街200号', '取消', NULL, NULL, NULL, NULL, NULL, NULL, '2026-02-10 08:30:00'),
(14, 'ORD20260220001', 4, 516.00, 3, '王五', '13800000004', '广东省广州市天河区天河城购物中心旁', '', 'alipay', '韵达快递', 'YD2024022000001', '2026-02-20 17:05:00', '2026-02-21 08:00:00', '2026-02-25 11:30:00', '2026-02-20 17:00:00'),
(15, 'ORD20260301001', 5, 158.00, 2, '赵六', '13800000005', '浙江省杭州市西湖区西湖大道200号', '', 'balance', '顺丰速运', 'SF2024030100001', '2026-03-01 10:25:00', '2026-03-02 09:00:00', NULL, '2026-03-01 10:20:00'),
(16, 'ORD20260310001', 2, 218.00, 1, '张三', '13800000002', '北京市北京市朝阳区三里屯路100号', '', 'balance', NULL, NULL, '2026-03-10 14:55:00', NULL, NULL, '2026-03-10 14:50:00');

-- ============================================
-- 订单详情数据
-- ============================================
INSERT INTO order_detail (order_id, product_id, product_name, product_image, price, quantity, create_time) VALUES
(1, 1, '海贼王路飞手办', '', 128.00, 1, '2025-10-10 15:00:00'),
(1, 2, '火影忍者鸣人手办', '', 158.00, 1, '2025-10-10 15:00:00'),
(2, 4, '原神刻晴手办', '', 268.00, 1, '2025-10-20 10:30:00'),
(3, 5, '原神甘雨手办', '', 298.00, 1, '2025-11-05 18:00:00'),
(3, 2, '火影忍者鸣人手办', '', 158.00, 1, '2025-11-05 18:00:00'),
(4, 6, '王者荣耀貂蝉手办', '', 198.00, 1, '2025-11-15 12:30:00'),
(5, 5, '原神甘雨手办', '', 298.00, 2, '2025-11-25 14:00:00'),
(6, 1, '海贼王路飞手办', '', 128.00, 1, '2025-12-01 20:00:00'),
(7, 8, '漫威钢铁侠手办', '', 358.00, 1, '2025-12-10 16:30:00'),
(8, 10, 'DIMOO太空旅行', '', 69.00, 2, '2025-12-20 09:20:00'),
(9, 9, 'DC蝙蝠侠手办', '', 248.00, 1, '2026-01-05 11:10:00'),
(10, 19, '明日方舟阿米娅手办', '', 188.00, 1, '2026-01-10 15:35:00'),
(11, 15, '龙珠孙悟空手办', '', 328.00, 1, '2026-01-20 10:00:00'),
(12, 3, '进击的巨人艾伦手办', '', 188.00, 1, '2026-02-01 13:00:00'),
(12, 4, '原神刻晴手办', '', 268.00, 1, '2026-02-01 13:00:00'),
(13, 10, 'DIMOO太空旅行', '', 69.00, 1, '2026-02-10 08:30:00'),
(14, 7, '漫威蜘蛛侠手办', '', 228.00, 1, '2026-02-20 17:00:00'),
(14, 3, '进击的巨人艾伦手办', '', 188.00, 1, '2026-02-20 17:00:00'),
(14, 16, 'LINE FRIENDS布朗熊', '', 49.00, 1, '2026-02-20 17:00:00'),
(14, 11, 'MOLLY校园系列', '', 59.00, 1, '2026-02-20 17:00:00'),
(15, 2, '火影忍者鸣人手办', '', 158.00, 1, '2026-03-01 10:20:00'),
(16, 18, '初音未来手办', '', 218.00, 1, '2026-03-10 14:50:00');

-- ============================================
-- 购物车数据
-- ============================================
INSERT INTO cart (user_id, product_id, quantity, create_time) VALUES
(2, 7, 1, '2026-03-12 10:00:00'),
(2, 12, 2, '2026-03-13 14:30:00'),
(3, 15, 1, '2026-03-10 09:00:00'),
(4, 18, 1, '2026-03-11 16:20:00'),
(5, 8, 1, '2026-03-14 11:45:00');

-- ============================================
-- 公告数据
-- ============================================
INSERT INTO notice (title, content, status, create_time) VALUES
('欢迎来到手办盲盒商城', '手办盲盒商城正式上线！我们为广大潮玩爱好者提供最新、最全的手办盲盒产品，包括动漫手办、游戏手办、影视手办等多种品类。快来挑选你喜欢的手办吧！', 1, '2025-10-01 09:00:00'),
('双十一活动预告', '双十一大促即将开始！全场手办满200减30，盲盒抽取享8折优惠，更有限量版手办等你来抢！活动时间：11月1日-11月11日', 1, '2025-10-28 10:00:00'),
('新品上架通知', '本周新上架多款热门手办，包括原神系列、海贼王系列等。原神甘雨战斗姿态手办、海贼王路飞经典战斗手办等爆款已经开售，数量有限，先到先得！', 1, '2025-11-15 08:30:00'),
('春节放假通知', '亲爱的用户，春节期间（1月28日-2月4日）商城正常运营，但物流可能有延迟，请提前下单。祝大家新年快乐，万事如意！', 1, '2026-01-20 14:00:00'),
('盲盒系列更新', '全新"经典收藏盲盒"系列上线！包含高达、圣斗士、龙珠等经典IP手办，每个盲盒都有机会抽到限量版，收藏价值极高。快来试试你的手气吧！', 1, '2026-02-15 10:00:00'),
('会员积分系统即将上线', '手办盲盒商城会员积分系统即将上线，购物即可累积积分，积分可兑换优惠券或精美礼品。敬请期待！', 1, '2026-03-01 09:00:00');
