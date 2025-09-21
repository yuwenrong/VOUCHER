# 优惠券系统 (Coupon System)

## 功能特性

### 核心功能
1. **优惠券领取** - 用户可以领取可用的优惠券
2. **优惠券回滚** - 支持已领取但未使用的优惠券回滚
3. **Redis库存管理** - 使用Lua脚本进行原子性库存操作

### 技术优化亮点
- **高并发支持**: 使用Redis + Lua脚本确保库存操作的原子性
- **防止超卖**: 通过Redis原子操作避免优惠券超发问题
- **性能优化**: Redis缓存提高查询和更新性能
- **最终一致性**: 数据库与Redis库存信息保持最终一致

## 技术架构

### 后端技术栈
- Spring Boot 3.5.6
- Spring Data JPA
- Spring Data Redis
- H2 Database (开发环境)
- Maven

### Redis Lua脚本
1. **claim_voucher.lua** - 原子性领取优惠券
2. **rollback_voucher.lua** - 原子性回滚优惠券
3. **init_voucher_inventory.lua** - 初始化优惠券库存

## API 端点

### 优惠券相关
- `GET /api/vouchers/available` - 获取可用优惠券列表
- `GET /api/vouchers` - 获取所有优惠券
- `GET /api/vouchers/{code}` - 根据代码获取优惠券详情
- `POST /api/vouchers/claim` - 领取优惠券
- `POST /api/vouchers/rollback` - 回滚优惠券
- `POST /api/vouchers/use` - 标记优惠券为已使用
- `POST /api/vouchers` - 创建新优惠券
- `GET /api/vouchers/inventory/{voucherId}` - 获取Redis中的当前库存

### 用户相关
- `GET /api/vouchers/user/{username}` - 获取用户的优惠券
- `GET /api/vouchers/user/{username}/rollbackable` - 获取用户可回滚的优惠券

### 用户管理
- `GET /api/users` - 获取所有用户
- `GET /api/users/{username}` - 根据用户名获取用户
- `POST /api/users` - 创建新用户

## 使用示例

### 1. 领取优惠券
```bash
curl -X POST http://localhost:8080/api/vouchers/claim \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "voucherCode": "SAVE10"
  }'
```

### 2. 回滚优惠券
```bash
curl -X POST http://localhost:8080/api/vouchers/rollback \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "voucherCode": "SAVE10"
  }'
```

### 3. 获取可用优惠券
```bash
curl http://localhost:8080/api/vouchers/available
```

## 数据模型

### 优惠券 (Voucher)
- 优惠券代码、名称、描述
- 折扣金额和类型 (固定金额/百分比)
- 最低订单金额
- 总数量和已领取数量
- 有效期时间范围
- 状态 (激活/非激活/过期)

### 用户 (User)
- 用户名、邮箱、姓名
- 电话号码
- 用户状态

### 用户优惠券关联 (UserVoucher)
- 用户和优惠券的关联关系
- 领取时间、使用时间、回滚时间
- 状态 (已领取/已使用/已过期/已回滚)

## Redis 数据结构

### 库存管理
- `voucher:inventory:{voucherId}` - 优惠券剩余库存
- `user:vouchers:{userId}` - 用户已领取的优惠券集合
- `user:used:{userId}` - 用户已使用的优惠券集合

## 启动说明

### 环境要求
- Java 17+
- Maven 3.6+
- Redis Server (可选，如果不使用Redis，系统会降级到纯数据库模式)

### 启动步骤
1. 启动Redis服务器 (可选)
```bash
redis-server
```

2. 编译并运行应用
```bash
mvn clean compile
mvn spring-boot:run
```

### 访问应用
- 应用端口: http://localhost:8080
- H2数据库控制台: http://localhost:8080/h2-console
- 数据库连接: jdbc:h2:mem:testdb (用户名: sa, 密码: password)

## 测试数据

系统启动时会自动创建测试数据:

### 测试用户
- john_doe (John Doe)
- jane_smith (Jane Smith)  
- admin_user (Admin User)

### 测试优惠券
- SAVE10 - 10%折扣优惠券 (总量100张)
- FIXED5 - $5固定金额优惠券 (总量50张)

## 异常处理

系统提供完善的异常处理机制:
- 优惠券不存在
- 用户不存在
- 优惠券不可用 (已过期/售罄/未开始)
- 重复领取
- 无法回滚 (已使用/未领取)

## 高并发优化

1. **Redis Lua脚本**: 确保库存操作的原子性
2. **最终一致性**: Redis库存与数据库异步同步
3. **连接池**: Redis连接池配置优化
4. **缓存策略**: 热点数据Redis缓存

这个优化后的优惠券系统通过Redis和Lua脚本实现了高并发场景下的库存管理，避免了传统数据库锁带来的性能问题。