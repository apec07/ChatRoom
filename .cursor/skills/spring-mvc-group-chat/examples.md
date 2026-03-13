# Examples

## Example prompt → expected output shape

### Input
User: 「請幫我創建群聊系統，後端的架構是 Java，Spring MVC」

### Output (outline)
- Architecture: packages + responsibilities
- Database: 3–4 tables (room/member/message + optional read receipt)
- REST endpoints: rooms + members + history + read marker
- WebSocket/STOMP: `/ws`, `/app/...`, `/topic/...`, `/user/queue/...`
- Scaffold: list of core Java files to generate

## Example file list (MVP)

- `pom.xml` (or Gradle)
- `src/main/java/com/example/chat/ChatApplication.java`
- `src/main/java/com/example/chat/config/WebSocketConfig.java`
- `src/main/java/com/example/chat/config/SecurityConfig.java`
- `src/main/java/com/example/chat/domain/ChatRoom.java`
- `src/main/java/com/example/chat/domain/ChatRoomMember.java`
- `src/main/java/com/example/chat/domain/ChatMessage.java`
- `src/main/java/com/example/chat/dto/CreateRoomRequest.java`
- `src/main/java/com/example/chat/dto/ChatMessageDto.java`
- `src/main/java/com/example/chat/repo/ChatRoomRepository.java`
- `src/main/java/com/example/chat/repo/ChatRoomMemberRepository.java`
- `src/main/java/com/example/chat/repo/ChatMessageRepository.java`
- `src/main/java/com/example/chat/service/ChatRoomService.java`
- `src/main/java/com/example/chat/service/ChatMessageService.java`
- `src/main/java/com/example/chat/web/ChatRoomController.java`
- `src/main/java/com/example/chat/web/ChatMessageController.java`
- `src/main/java/com/example/chat/ws/ChatWsController.java`
- `src/main/java/com/example/chat/error/ApiExceptionHandler.java`
- `src/main/resources/db/migration/V1__init_chat.sql`

## Example WebSocket routes

- Client sends: `/app/rooms/{roomId}/send`
- Subscribe: `/topic/rooms/{roomId}`
- Per-user: `/user/queue/rooms`
