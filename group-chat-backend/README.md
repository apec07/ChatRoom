# Group Chat Backend (Spring MVC)

MVP 群聊後端：REST（房間/成員/歷史/已讀）+ WebSocket/STOMP 即時訊息 + PostgreSQL（Flyway）。

## Tech
- Java 17
- Spring Boot (Spring MVC), Spring WebSocket (STOMP)
- Spring Data JPA
- PostgreSQL + Flyway

## Run (dev)

1. 啟動 PostgreSQL，建立資料庫（例如 `chat`）。
2. 設定環境變數（或改 `application.yml`）：
   - `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/chat`
   - `SPRING_DATASOURCE_USERNAME=postgres`
   - `SPRING_DATASOURCE_PASSWORD=postgres`
3. 啟動：

```bash
mvn spring-boot:run
```

## Auth（MVP）

為了讓骨架可直接跑起來，HTTP API 暫用 `X-User-Id` header 當作目前登入使用者（UUID）。
之後可替換為 JWT + Spring Security Principal（`userId`）。

## WebSocket/STOMP

- 連線端點：`/ws`（SockJS enabled）
- Send：`/app/rooms/{roomId}/send`
- Subscribe：`/topic/rooms/{roomId}`
