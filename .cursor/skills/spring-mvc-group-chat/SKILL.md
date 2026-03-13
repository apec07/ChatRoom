---
name: spring-mvc-group-chat
description: Design and scaffold a group chat backend in Java using Spring MVC patterns (typically Spring Boot + Spring MVC), including REST endpoints, WebSocket/STOMP real-time messaging, persistence schema, and layered architecture. Use when the user asks to build a group chat system, chat rooms, messaging, unread counts, WebSocket chat, or Spring MVC chat backend.
---

# Spring MVC Group Chat Backend

## Quick start (default assumptions)

If the user does not specify details, assume:
- Java 17, Maven, Spring Boot (with Spring MVC), Spring WebSocket (STOMP), Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway
- Real-time send/receive over WebSocket + STOMP
- REST for room management and message history
- Message persistence with delivery/read tracking per user (unread counts)

If the user explicitly rejects Spring Boot, keep the same layering and APIs, but avoid Boot-specific conveniences.

## Output contract (what to produce)

When applying this skill, produce:
1. **Architecture**: package layout + responsibilities (controller/service/repo/domain/dto/config)
2. **Data model**: tables/entities and key indexes
3. **API design**:
   - REST endpoints (rooms, members, history, unread)
   - WebSocket destinations (send, subscribe, user queue)
4. **Scaffold**: minimal compilable skeleton files (controllers, services, entities, configs, DTOs) matching the design
5. **Test plan**: a short checklist for manual verification (connect, join room, send, receive, history, unread)

Keep outputs concise; push deep details into `reference.md` when needed.

## Recommended package layout

Use a single root package, e.g. `com.example.chat`:
- `config/` (security, websocket, jackson, cors)
- `domain/` (JPA entities, enums)
- `dto/` (request/response payloads)
- `repo/` (Spring Data repositories)
- `service/` (business logic, transactions)
- `web/` (REST controllers)
- `ws/` (STOMP controllers, message mapping)
- `error/` (exception types + handler)

## Workflow

### Step 1: Pick scope level

Default to **MVP** unless user asks enterprise features.

**MVP includes**:
- Create/list rooms, add/remove members
- Send message, receive in real time
- Fetch message history (cursor pagination)
- Unread count per room, mark-read up to message

### Step 2: Choose message routing

Default:
- Client sends to `/app/rooms/{roomId}/send`
- Clients subscribe to `/topic/rooms/{roomId}`
- Per-user notifications to `/user/queue/rooms` (e.g., unread updates)

### Step 3: Persistence choices

Default to:
- `chat_room`, `chat_room_member`, `chat_message`, `chat_message_read`
- Cursor pagination by `(created_at, id)` with index

### Step 4: Generate scaffold

Generate the minimal set of files to support:
- WebSocket config + STOMP endpoints
- REST room endpoints + history
- Core services and repositories
- Entities and DTOs

Do not over-generate: focus on correctness and coherent naming.

## Guardrails

- Keep business logic in `service/`, not controllers.
- Use DTOs for API and WS payloads; do not expose entities directly.
- Transactions: message send + read markers should be transactional.
- Validate membership on send/history/read operations.
- Security: assume JWT auth; principal carries `userId`.

## Additional resources

- WebSocket/STOMP destinations, schema, and API templates: see [reference.md](reference.md)
- Example outputs and file list: see [examples.md](examples.md)
