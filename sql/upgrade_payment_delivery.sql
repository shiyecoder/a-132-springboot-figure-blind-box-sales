-- =====================================================
-- 支付流程 & 发货流程 数据库升级脚本
-- 执行前请先备份数据库
-- =====================================================

-- 1. sys_user 表增加余额和支付密码字段
ALTER TABLE sys_user
  ADD COLUMN balance DECIMAL(10, 2) DEFAULT 0.00 COMMENT '账户余额' AFTER email,
  ADD COLUMN pay_password VARCHAR(6) DEFAULT NULL COMMENT '支付密码（6位数字）' AFTER balance;

-- 2. orders 表增加支付方式和快递信息字段
ALTER TABLE orders
  ADD COLUMN pay_method VARCHAR(20) DEFAULT NULL COMMENT '支付方式（balance/wechat/alipay）' AFTER remark,
  ADD COLUMN express_company VARCHAR(50) DEFAULT NULL COMMENT '快递公司' AFTER pay_method,
  ADD COLUMN express_no VARCHAR(50) DEFAULT NULL COMMENT '快递单号' AFTER express_company;

-- 3. 给测试用户充值（可选，方便测试）
-- UPDATE sys_user SET balance = 10000.00 WHERE id = 1;
-- UPDATE sys_user SET balance = 5000.00 WHERE role_id = 2;
