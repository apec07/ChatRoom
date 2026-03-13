package com.example.chat.web;

import com.example.chat.dto.ChatMessageDto;
import com.example.chat.dto.MarkReadRequest;
import com.example.chat.dto.UnreadCountDto;
import com.example.chat.service.ChatMessageService;
import com.example.chat.service.CurrentUser;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms/{roomId}")
public class ChatMessageController {
  private final ChatMessageService chatMessageService;
  private final CurrentUser currentUser;

  public ChatMessageController(ChatMessageService chatMessageService, CurrentUser currentUser) {
    this.chatMessageService = chatMessageService;
    this.currentUser = currentUser;
  }

  @GetMapping("/messages")
  public List<ChatMessageDto> history(
      @PathVariable UUID roomId,
      @RequestParam(defaultValue = "50") int limit,
      @RequestParam(required = false) @DateTimeFormat(iso = ISO.DATE_TIME) Instant beforeCreatedAt,
      @RequestParam(required = false) UUID beforeId,
      Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    return chatMessageService.history(roomId, userId, limit, beforeCreatedAt, beforeId);
  }

  @PostMapping("/read")
  public void markRead(
      @PathVariable UUID roomId, @Valid @RequestBody MarkReadRequest req, Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    chatMessageService.markRead(roomId, userId, req.lastReadMessageId());
  }

  @GetMapping("/unread-count")
  public UnreadCountDto unread(@PathVariable UUID roomId, Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    return new UnreadCountDto(chatMessageService.unreadCount(roomId, userId));
  }
}

