# Reference: Spring MVC Group Chat (Java)

## MVP data model (PostgreSQL)

### Tables

#### `chat_room`
- `id` (uuid, pk)
- `type` (text) e.g. `GROUP`
- `name` (text, nullable)
- `created_at` (timestamptz)

Indexes:
- pk on `id`

#### `chat_room_member`
- `room_id` (uuid, fk -> chat_room.id)
- `user_id` (uuid) (or bigint, match your user table)
- `role` (text) e.g. `MEMBER`, `ADMIN`
- `joined_at` (timestamptz)
- `last_read_message_id` (uuid, nullable)

Constraints / indexes:
- pk (`room_id`, `user_id`)
- index (`user_id`, `room_id`)

#### `chat_message`
- `id` (uuid, pk)
- `room_id` (uuid, fk -> chat_room.id)
- `sender_id` (uuid)
- `content` (text)
- `content_type` (text) e.g. `TEXT`
- `created_at` (timestamptz)

Indexes:
- index (`room_id`, `created_at`, `id`) for cursor pagination

#### `chat_message_read` (optional if you only need “read up to” per member)
Only required if you need per-message read receipts.
- `message_id` (uuid, fk -> chat_message.id)
- `user_id` (uuid)
- `read_at` (timestamptz)

Constraints / indexes:
- pk (`message_id`, `user_id`)
- index (`user_id`, `read_at`)

### Unread count strategy (MVP)

Use **last read pointer per member**:
- `chat_room_member.last_read_message_id` (or `last_read_at`)
- Unread = messages in room after that pointer

This avoids writing one row per message per user.

## REST API (MVP)

Base path: `/api`

### Rooms
- `POST /rooms`
  - body: `{ "name": "string" }`
  - returns: room id
- `GET /rooms`
  - returns rooms current user belongs to + unread counts
- `POST /rooms/{roomId}/members`
  - body: `{ "userId": "uuid", "role": "MEMBER" }`
- `DELETE /rooms/{roomId}/members/{userId}`

### History (cursor pagination)
- `GET /rooms/{roomId}/messages?limit=50&beforeCreatedAt=...&beforeId=...`
  - returns messages ordered newest->oldest (or oldest->newest; pick one and be consistent)

### Read marker / unread
- `POST /rooms/{roomId}/read`
  - body: `{ "lastReadMessageId": "uuid" }`
- `GET /rooms/{roomId}/unread-count`

## WebSocket/STOMP

### Endpoints
- WebSocket handshake endpoint: `/ws`
- SockJS optional: enabled by default for browser compatibility

### Destinations

Client sends:
- `/app/rooms/{roomId}/send`

Clients subscribe:
- `/topic/rooms/{roomId}` (broadcast messages)

Per-user:
- `/user/queue/rooms` (room list updates, unread updates, moderation events)

### Payloads (DTOs)

Send request:
```json
{ "content": "hello", "clientMessageId": "uuid-optional" }
```

Broadcast message:
```json
{
  "id": "uuid",
  "roomId": "uuid",
  "senderId": "uuid",
  "content": "hello",
  "createdAt": "2026-03-13T00:00:00Z"
}
```

## Security notes (JWT)

Assume:
- HTTP requests authenticated via `Authorization: Bearer <jwt>`
- WebSocket authenticated via a handshake interceptor or a channel interceptor
- Principal contains `userId` (string/uuid)

## Minimal implementation checklist

- Validate room membership on:
  - history fetch
  - send message
  - mark read
- Transaction boundaries:
  - message save + publish
- Error handling:
  - 404 room not found
  - 403 not a member
  - 400 validation (empty content, limit bounds)
