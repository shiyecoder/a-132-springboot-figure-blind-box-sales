# 基于SpringBoot+Vue的手办盲盒销售系统的设计与实现

**项目编号** `A-132`  
**技术栈** SpringBoot / Vue

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 A-132，基于SpringBoot+Vue的手办盲盒销售系统的设计与实现」。具体材料以回复为准。

## 项目简介

本系统为专业化潮玩手办商城系统，有效打破传统渠道壁垒，为爱好者提供便捷的线上选购渠道，丰富商品展示与互动形式。同时为商家搭建数字化运营平台，助力精准触达目标客群，提升销售效率。

为管理员提供订单、用户、商品、角色、Blindbox、菜单等后台管理能力，保证基础数据可维护、业务记录可追溯。

#### 适用角色

- **表格字段**　ID、角色名称、角色标识、描述、创建时间、操作。
- **操作**　新增 / 编辑 / 分配菜单 / 删除。

#### 核心功能

**系统特点**

- **前后台双端**　前台面向消费者（FrontLayout），后台面向管理员（AdminLayout），两端 UI 风格差异化设计。
- **余额支付体系**　内置账户余额 + 6 位数字支付密码机制，订单支付与盲盒抽取均需密码二次确认。
- **动态权限菜单**　管理后台菜单由 sys_role_menu 关联表驱动，登录后按角色动态加载。

- **Hero 横幅**　渐变彩色光斑背景 + Slogan "拆出你的快乐宇宙" + 两个 CTA 按钮（立即探索 / 抽盲盒）+ 三项数据展示。

- **表格字段**　ID、头像、用户名、昵称、角色、手机、邮箱、余额、状态（el-switch 切换）、创建时间、操作。

- **界面采用经典后台三栏结构**　顶部栏（系统名称 + 当前用户 + 退出） + 左侧菜单（按模块折叠） + 右侧内容区（路由视图）。菜单项与路由表一一对应，登录后按角色加载。

- **展示列**　订单编号 / 用户ID / 订单总金额 / 订单状态：0-待付款，1-已付款，2-已发货，3-已完成，4-已取消 / 收货人 / 联系电话 / 收货地址 / 订单备注。

- **展示列**　商品名称 / 分类ID / 商品价格 / 原价 / 库存数量 / 销量 / 商品主图 / 商品描述。

- **展示列**　用户名 / 密码 / 昵称 / 头像路径 / 手机号 / 邮箱 / 账户余额 / 支付密码（6位数字）。

**用户身份识别**

Axios 请求拦截器自动在 Header 中注入 user-id，作为后端识别当前用户的依据。路由守卫检查 user.id 是否存在，未登录跳转登录页。管理员菜单二次校验 user.roleId === 1。

充值、订单支付、盲盒抽取均强制校验支付密码（SysUserServiceImpl.verifyPayPassword）。

**数据完整性保护**

- **客户端篡改订单金额**　OrdersServiceImpl.create() 服务端按 productMapper.selectById 重新查询商品价格计算总额。
- **越权操作**　pay() 校验 order.getUserId().equals(userId) 防止支付他人订单。

**后端优化**

MyBatis map-underscore-to-camel-case: true 自动驼峰映射，减少手写。仪表盘统计接口在 Controller 内一次性聚合多项指标，前端单次请求即可渲染所有图表。

#### 系统设计

本系统的核心玩法 —— 盲盒抽取，采用累积概率随机命中算法，全过程在一个事务内完成"鉴权 + 扣款 + 抽奖 + 生成订单"。

**算法说明**

当 $r \le s_k$ 时命中第 $k$ 件商品。若浮点累积误差导致未命中，则兜底返回最后一件商品。

## 界面截图

[![演示视频 00:02](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/01.jpg)
[![演示视频 00:08](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/02.jpg)

[![演示视频 00:11](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/03.jpg)
[![演示视频 00:43](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/04.jpg)

[![用户登录页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/05.jpg)
[![前台首页](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/06.jpg)

[![前台商品详情页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/07.jpg)
[![前台盲盒列表页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/08.jpg)

[![购物车页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/09.jpg)
[![确认商品页面](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/a-132/10.jpg)

图片来自演示视频截帧、项目文档中的界面图。

### 演示视频

原项目包含演示视频。联系时发送「领取项目 A-132」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
