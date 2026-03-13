package com.example.chat.ws;

import com.example.chat.dto.ChatMessageDto;
import com.example.chat.dto.SendMessageRequest;
import com.example.chat.service.ChatMessageService;
import com.example.chat.service.CurrentUser;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWsController {
  private final ChatMessageService chatMessageService;
  private final CurrentUser currentUser;
  private final SimpMessagingTemplate messagingTemplate;

  public ChatWsController(
      ChatMessageService chatMessageService,
      CurrentUser currentUser,
      SimpMessagingTemplate messagingTemplate) {
    this.chatMessageService = chatMessageService;
    this.currentUser = currentUser;
    this.messagingTemplate = messagingTemplate;
  }

  @MessageMapping("/rooms/{roomId}/send")
  public void send(
      @DestinationVariable UUID roomId, @Payload @Valid SendMessageRequest req, Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    ChatMessageDto dto = chatMessageService.send(roomId, userId, req.content());
    messagingTemplate.convertAndSend("/topic/rooms/" + roomId, dto);
  }
}

