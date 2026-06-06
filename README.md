# mymalldemo1 - 分布式电商秒杀系统

基于 Spring Boot 的前后端分离电商系统，实现了商品管理、购物车、订单、秒杀优惠券等核心模块。

## 技术栈

| 技术 | 说明 |
|------|------|
| Spring Boot 2.6 | 基础框架 |
| Spring Security + JWT | 用户认证 |
| Redis (Redisson) | 分布式锁、缓存、秒杀库存 |
| MySQL + MyBatis Plus | 持久化 |
| RabbitMQ | 延迟消息（订单超时取消） |
| Elasticsearch | 商品搜索 |

## 项目模块

```
mymalldemo1/
├── controller/          # 接口层
│   ├── CartController       # 购物车
│   ├── OrderController      # 订单
│   ├── ProductController    # 商品
│   ├── SeckillCouponController  # 秒杀优惠券
│   └── UserController       # 用户/地址
├── service/             # 业务层
│   └── impl/
├── mapper/              # 数据访问层
├── model/               # 实体类
├── dto/                 # 数据传输对象
└── config/              # 配置类
```

## 本地启动

### 1. 环境要求

- JDK 8+
- MySQL 8+
- Redis 6+
- Elasticsearch 7.x（可选，搜索功能）
- RabbitMQ 3.x（可选，延迟消息功能）

### 2. 数据库初始化

```sql
-- 创建数据库
CREATE DATABASE mymall DEFAULT CHARACTER SET utf8mb4;

-- 导入数据库脚本
SOURCE mymall_db.sql;
```

### 3. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库和 Redis 连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mymall?useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password
  redis:
    host: localhost
    port: 6379
```

### 4. 启动

```bash
mvn spring-boot:run
```

访问 Swagger 文档：http://localhost:8080/swagger-ui/

## 接口文档

### 用户模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /auth/login` | POST | 用户登录 |
| `POST /auth/register` | POST | 用户注册 |
| `GET /user/address/list` | GET | 地址列表 |
| `POST /user/address/add` | POST | 添加地址 |

### 商品模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `GET /product/list?pageNum=0&pageSize=10` | GET | 商品列表（分页） |
| `GET /product/{id}` | GET | 商品详情 |
| `GET /product/search?keyword=xxx` | GET | 商品搜索（ES） |

### 购物车模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /user/cart/add` | POST | 加入购物车 |
| `GET /user/cart/list` | GET | 购物车列表 |
| `PUT /user/cart/check?id=1` | PUT | 切换勾选状态 |
| `PUT /user/cart/update` | PUT | 修改数量 |
| `POST /user/cart/batchDelete` | POST | 批量删除 |
| `DELETE /user/cart/delete/{id}` | DELETE | 删除单个商品 |

### 订单模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /order/create` | POST | 创建订单（扣库存） |
| `GET /user/order/list` | GET | 我的订单列表 |
| `GET /user/order/{orderSn}` | GET | 订单详情 |
| `GET /user/order/{orderSn}/items` | GET | 订单商品列表 |
| `POST /user/order/pay?orderSn=xxx` | POST | 支付订单 |
| `POST /user/order/cancel?orderSn=xxx` | POST | 取消订单 |

### 秒杀优惠券模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /seckill/coupon/{id}` | POST | 抢券 |
| `GET /seckill/coupon/list` | GET | 秒杀优惠券列表 |

### 管理端（需管理员权限）

| 接口 | 方法 | 说明 |
|------|------|------|
| `POST /admin/product/create` | POST | 创建商品 |
| `PUT /admin/product/update` | POST | 更新商品 |
| `DELETE /admin/product/delete/{id}` | DELETE | 删除商品 |
| `GET /admin/product/list?pageNum=0&pageSize=10` | GET | 商品列表（分页） |
| `POST /seckill/admin/coupon/create` | POST | 创建秒杀优惠券 |
| `POST /seckill/admin/coupon/{id}/preload` | POST | 预热库存到Redis |

## 核心功能说明

### 1. 秒杀优惠券

- Redis 分布式锁（Redisson）保护库存扣减
- 下单前双重检查库存（锁外粗检 + 锁内精检）
- 创建优惠券时自动预热库存到 Redis
- 乐观锁扣减数据库库存（版本号控制）
- 根据秒杀时间段自动计算状态（未开始/进行中/已结束）

### 2. 订单库存扣减

- 创建订单时实时扣减商品库存
- 库存不足时抛异常，整个事务回滚
- 支持收货人地址管理，下单时选择地址

### 3. 购物车

- 支持商品勾选状态切换
- 支持批量删除
- 下单后自动清空已结算商品

## 数据库表结构

主要表：`ums_user`（用户）、`pms_product`（商品）、`cms_cart`（购物车）、`oms_order`（订单）、`sms_coupon`（优惠券）、`ums_address`（地址）

## License

MIT
