# Goods Trade — 商品交易系统

基于 Spring Boot 3 + Spring Cloud 的微服务商品交易平台，采用 DDD 分层，支持用户预存账户购买、商家 SKU/库存管理、日结对账。

## 架构

| 服务 | 端口 | 职责 |
|------|------|------|
| gateway-service | 8080 | API 网关 |
| user-service | 8081 | 用户 |
| merchant-service | 8082 | 商家 |
| catalog-inventory-service | 8083 | 商品目录 + 库存（单进程双 BC） |
| account-service | 8084 | 用户/商家账户、充值、支付、退款 |
| order-service | 8085 | 订单、下单编排、取消、退款 |
| settlement-service | 8086 | 日结、差异记录 |

基础设施：MySQL 8、Redis 7（`docker-compose.yml`）。

## 数据库

- **汇总脚本（含表/字段中文备注）**：[`scripts/sql/goodstrade_schema.sql`](scripts/sql/goodstrade_schema.sql)
- 各服务仍通过 Flyway 在启动时自动迁移（`*/src/main/resources/db/migration/`）
- 手工建库示例：

```bash
docker compose up -d mysql
mysql -h127.0.0.1 -uroot -proot -e "CREATE DATABASE IF NOT EXISTS goodstrade DEFAULT CHARSET utf8mb4;"
mysql -h127.0.0.1 -uroot -proot goodstrade < scripts/sql/goodstrade_schema.sql
```

## 快速启动

```bash
# 1. 启动 MySQL + Redis
docker compose up -d

# 2. 编译并测试（JaCoCo 行覆盖率 ≥ 80%）
mvn verify
# 或
./scripts/verify.sh

# 3. 分别启动各服务（需先完成步骤 1）
mvn -pl user-service spring-boot:run
mvn -pl merchant-service spring-boot:run
mvn -pl catalog-inventory-service spring-boot:run
mvn -pl account-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl settlement-service spring-boot:run
mvn -pl gateway-service spring-boot:run
```

通过网关访问：`http://localhost:8080/api/v1/...`

## 核心 API 示例

```bash
# 创建用户 / 商家
curl -X POST http://localhost:8080/api/v1/users -H 'Content-Type: application/json' -d '{"username":"alice"}'
curl -X POST http://localhost:8080/api/v1/merchants -H 'Content-Type: application/json' -d '{"name":"shop1"}'

# 充值
curl -X POST http://localhost:8080/api/v1/users/1/account/deposits \
  -H 'Content-Type: application/json' -d '{"amount":"1000.00"}'

# 创建 SKU 并初始化库存
curl -X POST http://localhost:8080/api/v1/merchants/1/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"SKU001","name":"商品A","price":"9.99","initialQuantity":100}'

# 下单
curl -X POST http://localhost:8080/api/v1/users/1/orders \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: order-001' \
  -d '{"merchantId":1,"sku":"SKU001","quantity":2}'

# 取消（仅待支付）/ 退款（仅已支付）
curl -X POST http://localhost:8080/api/v1/users/1/orders/1/cancel
curl -X POST http://localhost:8080/api/v1/users/1/orders/1/refund

# 手动触发日结
curl -X POST 'http://localhost:8080/api/v1/merchants/1/settlements/trigger?date=2026-06-01'
```

## 业务规则

- **待支付** 可取消；**已支付** 仅可退款（库存与账户补偿回滚）
- SKU 创建后**不可改价**
- 结算：自然日对比「已售金额」与「用户扣款金额」，不一致写入 `settlement_discrepancies`
- MVP 无鉴权，通过路径 `userId` / `merchantId` 识别主体

## DDD 模块结构（每服务）

```
domain/          # Aggregate、Repository 接口、领域服务
application/     # 用例编排、Command/DTO
interfaces/      # REST、定时任务
infrastructure/  # MyBatis、Redis、Feign
```

## 测试与 CI

- 覆盖率门槛：**80%**（`pom.xml` 中 `jacoco.line.coverage.minimum`）
- GitHub Actions：`.github/workflows/ci.yml`
- 本地：`mvn verify` 或 `./scripts/verify.sh`
