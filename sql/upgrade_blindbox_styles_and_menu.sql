-- ============================================
-- 升级脚本：扩充每个盲盒系列至 6 款，并合并后台菜单
-- 适用版本：在 blindbox.sql 初始化之后执行
-- 执行方式：mysql -u root -p blindbox < sql/upgrade_blindbox_styles_and_menu.sql
-- ============================================

USE blindbox;

-- ---------- 一、扩充盲盒款式（每个系列 6 款，概率合计 100）----------
-- 清空旧关联
DELETE FROM blind_box_product;

-- 系列1 动漫明星盲盒（6 款）
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
(1, 1, 20.00),   -- 海贼王路飞手办
(1, 2, 20.00),   -- 火影忍者鸣人手办
(1, 3, 15.00),   -- 进击的巨人艾伦手办
(1, 18, 20.00),  -- 初音未来手办
(1, 7, 15.00),   -- 漫威蜘蛛侠手办（跨域加入提升丰富度）
(1, 9, 10.00);   -- DC蝙蝠侠手办（隐藏稀有款）

-- 系列2 游戏英雄盲盒（6 款）
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
(2, 4, 20.00),   -- 原神刻晴
(2, 5, 20.00),   -- 原神甘雨
(2, 6, 20.00),   -- 王者荣耀貂蝉
(2, 19, 20.00),  -- 明日方舟阿米娅
(2, 13, 12.00),  -- 高达RX-78-2（稀有）
(2, 14, 8.00);   -- 圣斗士星矢（隐藏款）

-- 系列3 潮玩设计师盲盒（6 款）
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
(3, 10, 22.00),  -- DIMOO太空旅行
(3, 11, 22.00),  -- MOLLY校园系列
(3, 12, 22.00),  -- SKULLPANDA夜之城
(3, 16, 14.00),  -- LINE FRIENDS布朗熊
(3, 17, 14.00),  -- 角落生物猫咪
(3, 20, 6.00);   -- 哈利波特套装（隐藏款）

-- 系列4 经典收藏盲盒（6 款）
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
(4, 13, 18.00),  -- 高达RX-78-2
(4, 14, 18.00),  -- 圣斗士星矢
(4, 15, 18.00),  -- 龙珠孙悟空
(4, 8, 18.00),   -- 漫威钢铁侠
(4, 9, 18.00),   -- DC蝙蝠侠
(4, 7, 10.00);   -- 漫威蜘蛛侠（隐藏款）

-- 系列5 萌趣生活盲盒（6 款）
INSERT INTO blind_box_product (series_id, product_id, probability) VALUES
(5, 16, 22.00),  -- LINE FRIENDS布朗熊
(5, 17, 22.00),  -- 角落生物猫咪
(5, 20, 18.00),  -- 哈利波特套装
(5, 10, 16.00),  -- DIMOO太空旅行
(5, 11, 14.00),  -- MOLLY校园
(5, 18, 8.00);   -- 初音未来（隐藏款）

-- ---------- 二、合并后台菜单（商品管理 → 盲盒管理）----------
-- 先清掉旧的角色-菜单关联（基于 id=6/9 的）以免外键错乱
DELETE FROM sys_role_menu WHERE menu_id IN (6, 9);

-- 把原 商品管理(id=6) 改名为 盲盒管理，图标改为 Present
UPDATE sys_menu SET name = '盲盒管理', icon = 'Present' WHERE id = 6;

-- 将原 盲盒系列(id=10) 挂到新的 盲盒管理(id=6) 下，并调整排序
UPDATE sys_menu SET parent_id = 6, sort_order = 3 WHERE id = 10;

-- 删除原 盲盒管理 顶层分组(id=9)
DELETE FROM sys_menu WHERE id = 9;

-- 重新给 admin(role_id=1) 授予合并后的盲盒管理菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES (1, 6);
-- 普通用户(role_id=2) 不分配后台菜单
