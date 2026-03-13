package com.example.chat.web;

import com.example.chat.dto.AddMemberRequest;
import com.example.chat.dto.CreateRoomRequest;
import com.example.chat.dto.CreateRoomResponse;
import com.example.chat.dto.RoomSummaryDto;
import com.example.chat.service.ChatRoomService;
import com.example.chat.service.CurrentUser;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rooms")
public class ChatRoomController {
  private final ChatRoomService chatRoomService;
  private final CurrentUser currentUser;

  public ChatRoomController(ChatRoomService chatRoomService, CurrentUser currentUser) {
    this.chatRoomService = chatRoomService;
    this.currentUser = currentUser;
  }

  @PostMapping
  public CreateRoomResponse create(@Valid @RequestBody CreateRoomRequest req, Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    UUID roomId = chatRoomService.createRoom(userId, req.name());
    return new CreateRoomResponse(roomId);
  }

  @GetMapping
  public List<RoomSummaryDto> listMine(Principal principal) {
    UUID userId = currentUser.requireUserId(principal);
    return chatRoomService.listMyRooms(userId);
  }

  @PostMapping("/{roomId}/members")
  public void addMember(
      @PathVariable UUID roomId, @Valid @RequestBody AddMemberRequest req, Principal principal) {
    UUID actor = currentUser.requireUserId(principal);
    chatRoomService.addMember(actor, roomId, req.userId());
  }

  @DeleteMapping("/{roomId}/members/{userId}")
  public void removeMember(
      @PathVariable UUID roomId, @PathVariable UUID userId, Principal principal) {
    UUID actor = currentUser.requireUserId(principal);
    chatRoomService.removeMember(actor, roomId, userId);
  }
}

