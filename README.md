# DDD + Event-Driven + CDC Dual Pipeline Demo

Spring Boot 3.2.5 + JDK 21 demo demonstrating DDD layered architecture with event-driven architecture and CDC dual-pipeline synchronization to Apache Doris OLAP.

## Architecture

```
REST/Dubbo → AppService → Domain → MySQL
                          │
                          └─ Spring Event (@TransactionalEventListener AFTER_COMMIT)
                                  → RocketMQ → DorisSyncConsumer → Doris (链路1)

MySQL binlog → Canal → RocketMQ → CanalDorisConsumer → Doris (链路2, 兜底)
```

## Tech Stack

| Component | Version |
|-----------|---------|
| Spring Boot | 3.2.5 |
| JDK | 21 |
| MyBatis-Plus | 3.5.5 |
| MySQL | 8.0 (binlog ROW) |
| Redis | 7 |
| RocketMQ | 5.3.2 (rocketmq-spring-boot-starter 2.3.0) |
| Dubbo | 3.2.10 |
| Nacos | 2.2.3 |
| Canal | 1.1.7 |
| Apache Doris | 2.1 (all-in-one) |

## Project Structure

```
src/main/java/com/demo/
├── domain/                    # DDD Domain Layer
│   ├── model/                 # Aggregate Root, Value Objects
│   │   ├── Order.java         # Order aggregate
│   │   └── OrderStatus.java   # Status enum
│   ├── event/                 # Domain Events
│   │   ├── OrderCreatedEvent.java
│   │   └── OrderStatusChangedEvent.java
│   └── repository/            # Repository Interfaces
│       └── OrderRepository.java
├── application/               # Application Layer
│   ├── service/
│   │   └── OrderApplicationService.java
│   └── dto/
│       ├── CreateOrderCmd.java
│       ├── OrderDTO.java
│       └── ...
├── infrastructure/            # Infrastructure Layer
│   ├── persistence/           # MyBatis-Plus
│   ├── mq/                    # RocketMQ Producer/Consumer
│   ├── canal/                 # Canal Client
│   └── datasource/            # MySQL + Doris DataSource
└── interfaces/                # Interface Layer
    ├── rest/                  # REST Controllers
    └── rpc/                   # Dubbo RPC
```

## Quick Start

### Prerequisites

- JDK 21
- Maven 3.8+
- Docker & Docker Compose

### Start All Services

```bash
./docker-start.sh
```

This will:
1. Build the application with Maven
2. Start MySQL, Redis, RocketMQ, Nacos, Canal, Doris
3. Start the application container

### Stop All Services

```bash
./docker-stop.sh
```

### Cleanup (remove volumes)

```bash
docker compose down -v
```

## Port Reference

| Service | Port |
|---------|------|
| Application (REST) | 8080 |
| Application (Dubbo) | 20880 |
| MySQL | 3306 |
| Redis | 6379 |
| RocketMQ NameServer | 9876 |
| RocketMQ Broker | 10911 |
| RocketMQ Console | 8081 |
| Nacos | 8848 |
| Canal | 11111 |
| Doris FE (HTTP) | 8030 |
| Doris BE (JDBC) | 9030 |

## API Examples

### 1. Create Order

```bash
curl -X POST http://localhost:8080/api/orders/create \
  -H "Content-Type: application/json" \
  -d '{"userId": 1001, "amount": 99.99}'
```

Response:
```json
{
  "id": 1,
  "orderId": "a1b2c3d4...",
  "userId": 1001,
  "amount": 99.99,
  "status": "CREATED",
  "createTime": "2024-01-01T10:00:00",
  "updateTime": "2024-01-01T10:00:00"
}
```

### 2. Pay Order

```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/pay
```

### 3. Ship Order

```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/ship
```

### 4. Complete Order

```bash
curl -X POST http://localhost:8080/api/orders/{orderId}/complete
```

### 5. Query Order

```bash
curl http://localhost:8080/api/orders/{orderId}
```

## Verify Data Sync

### Check MySQL

```bash
docker exec -it demo-mysql mysql -uroot -proot123 -e "SELECT * FROM demo.order;"
```

### Check Doris (链路1: Event → MQ → Doris)

```bash
docker exec -it demo-doris mysql -h127.0.0.1 -P9030 -uroot -e "SELECT * FROM demo.dwd_order;"
```

### Check Canal CDC (链路2: Binlog → Canal → MQ → Doris)

1. Insert directly into MySQL (bypass application):
```bash
docker exec -it demo-mysql mysql -uroot -proot123 -e \
  "INSERT INTO demo.order (order_id, user_id, amount, status) VALUES ('test-cdc-001', 9999, 199.99, 0);"
```

2. Wait a few seconds, then check Doris:
```bash
docker exec -it demo-doris mysql -h127.0.0.1 -P9030 -uroot -e \
  "SELECT * FROM demo.dwd_order WHERE order_id='test-cdc-001';"
```

### Check RocketMQ Console

Open http://localhost:8081 to view message flow in topics:
- `ORDER_EVENT_TOPIC` (链路1)
- `CDC_ORDER_TOPIC` (链路2)

## Configuration

All configurations use `${ENV:default}` placeholders:

```yaml
spring:
  datasource:
    url: ${MYSQL_URL:jdbc:mysql://localhost:3306/demo...}
    username: ${MYSQL_USERNAME:root}
    password: ${MYSQL_PASSWORD:root123}

doris:
  datasource:
    jdbc-url: ${DORIS_JDBC_URL:jdbc:mysql://localhost:9030/demo}
```

## Order Status Flow

```
CREATED (0) → PAID (1) → SHIPPED (2) → COMPLETED (3)
```

Invalid transitions throw `IllegalStateException`.

## Key Design Points

1. **@TransactionalEventListener(AFTER_COMMIT)**: Events are published only after the transaction commits
2. **Doris UNIQUE KEY**: `UNIQUE KEY(order_id)` + `UPSERT INTO` guarantees idempotent consumption
3. **Dual Pipeline**:
   - Pipeline 1 (primary): Application events → RocketMQ → Doris
   - Pipeline 2 (fallback): MySQL binlog → Canal → RocketMQ → Doris
4. **Independent Doris DataSource**: Separate HikariCP with `doris.datasource.jdbc-url`
