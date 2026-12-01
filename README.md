# 🎫 Ticket System Plus · 演出票务系统后端

基于 **Spring Boot + MyBatis-Plus + MySQL** 的演出售票后端服务，实现活动查询、票档库存管理与下单流程，重点解决**并发下单时的库存超卖问题**。

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-6DB33F?logo=springboot)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql&logoColor=white)

> 本项目是票务系统的第二版：第一版使用 Spring Data JPA 实现，本版重构为 MyBatis-Plus，以便更精细地控制 SQL（尤其是库存扣减语句）。

---

## ✨ 核心设计

### 1. 数据库原子操作防止超卖

并发抢票时，如果采用「先查询库存 → 再判断 → 再扣减」的写法，多个请求可能同时读到相同的余量，导致超卖。

本项目将「判断 + 扣减」合并为**一条带条件的 UPDATE 语句**，由数据库行锁保证原子性：

```sql
UPDATE ticket_inventory
SET available_stock = available_stock - #{quantity}
WHERE id = #{inventoryId}
  AND available_stock >= #{quantity}
```

- 返回影响行数 `1` → 扣减成功
- 返回影响行数 `0` → 库存不足，直接拒绝下单

### 2. 事务保证下单一致性

下单流程（校验用户 → 校验票档 → 扣减库存 → 生成订单）使用 `@Transactional` 包裹：任何一步失败，**已扣减的库存会自动回滚**，不会出现「库存扣了但订单没生成」的情况。

### 3. 取消订单：条件更新防止重复恢复库存

取消订单时，先用带状态条件的 UPDATE 将订单置为已取消，**只有更新成功（影响行数为 1）才恢复库存**，并发重复取消或对已取消订单再次取消不会导致库存被多次加回：

```sql
UPDATE ticket_order
SET status = 'CANCELLED'
WHERE order_no = #{orderNo}
  AND status = 'PENDING'
```

状态变更与库存恢复在同一事务中完成，任一步失败整体回滚。

### 4. 统一异常处理

通过 `@RestControllerAdvice` 全局捕获异常，返回统一格式的错误响应：

| 异常类型 | HTTP 状态码 | 场景 |
|---|---|---|
| `BusinessException` | 自定义（404 / 409 / 500 等） | 用户或订单不存在、库存不足、订单状态不允许取消 |
| `IllegalArgumentException` | 409 | 请求参数非法 |

```json
{ "status": 409, "message": "库存不足或票档不存在" }
```

---

## 📡 接口列表

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/events` | 查询活动列表 |
| GET | `/events/{id}` | 查询活动详情 |
| POST | `/orders` | 创建订单（返回订单号，HTTP 201） |
| GET | `/orders/{orderNo}` | 按订单号查询订单 |
| GET | `/orders/user/{userId}` | 查询用户的全部订单 |
| POST | `/orders/{orderNo}/cancel` | 取消订单并恢复库存 |

**创建订单示例**

```http
POST http://localhost:8080/orders
Content-Type: application/json

{
  "userId": 1,
  "inventoryId": 1,
  "quantity": 2
}
```

---

## 🗄️ 数据模型

```mermaid
erDiagram
    t_user ||--o{ ticket_order : "下单"
    event ||--o{ ticket_inventory : "包含票档"
    ticket_inventory ||--o{ ticket_order : "被购买"

    t_user { bigint id string username }
    event { bigint id string name string venue }
    ticket_inventory { bigint id bigint event_id string ticket_type int available_stock }
    ticket_order { bigint id string order_no int quantity decimal total_amount string status }
```

完整建表语句见 [`sql/schema.sql`](sql/schema.sql)。

---

## 🚀 快速开始

**环境要求**：JDK 21、Maven 3.9+、MySQL 8.x

```bash
# 1. 初始化数据库
mysql -u root -p < sql/schema.sql

# 2. 配置数据库密码：复制 application-local.properties.example 为 application-local.properties 并填入密码
#    （也可通过环境变量 DB_URL / DB_USERNAME / DB_PASSWORD 配置）

# 3. 启动
./mvnw spring-boot:run
```

启动后可使用 IDEA 打开 `src/main/resources/order-test.http` 直接发送测试请求。

---

## 📁 项目结构

```
src/main/java/com/example/ticketsystemplus
├── controller   # 接口层：接收请求、返回响应
├── service      # 业务层：下单流程、参数校验、事务控制
├── mapper       # 数据访问层：MyBatis-Plus Mapper + 自定义 SQL
├── entity       # 数据库实体
├── dto          # 请求 / 响应对象
└── exception    # 业务异常与全局异常处理
```

---

## 🗺️ 后续计划

- [ ] 引入 **Redis** 缓存活动详情等热点数据（已添加依赖，待实现）
- [ ] 高并发场景下用 Redis 预扣库存 + Lua 脚本，减轻数据库压力
- [ ] 使用 `@Valid` + Bean Validation 替代手动参数校验
- [ ] 订单超时未支付自动取消并释放库存
- [ ] 补充并发下单的单元测试与压测数据
