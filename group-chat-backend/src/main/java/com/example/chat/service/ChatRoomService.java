package com.example.chat.service;

import com.example.chat.domain.ChatRoom;
import com.example.chat.domain.ChatRoomMember;
import com.example.chat.domain.ChatRoomMemberId;
import com.example.chat.domain.ChatRoomMemberRole;
import com.example.chat.domain.ChatRoomType;
import com.example.chat.dto.RoomSummaryDto;
import com.example.chat.error.ApiException;
import com.example.chat.repo.ChatMessageRepository;
import com.example.chat.repo.ChatRoomMemberRepository;
import com.example.chat.repo.ChatRoomRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatRoomService {
  private final ChatRoomRepository chatRoomRepository;
  private final ChatRoomMemberRepository chatRoomMemberRepository;
  private final ChatMessageRepository chatMessageRepository;

  public ChatRoomService(
      ChatRoomRepository chatRoomRepository,
      ChatRoomMemberRepository chatRoomMemberRepository,
      ChatMessageRepository chatMessageRepository) {
    this.chatRoomRepository = chatRoomRepository;
    this.chatRoomMemberRepository = chatRoomMemberRepository;
    this.chatMessageRepository = chatMessageRepository;
  }

  @Transactional
  public UUID createRoom(UUID creatorUserId, String name) {
    UUID roomId = UUID.randomUUID();
    ChatRoom room = new ChatRoom(roomId, ChatRoomType.GROUP, name, Instant.now());
    chatRoomRepository.save(room);

    ChatRoomMember creatorMember =
        new ChatRoomMember(new ChatRoomMemberId(roomId, creatorUserId), ChatRoomMemberRole.ADMIN, Instant.now());
    chatRoomMemberRepository.save(creatorMember);

    return roomId;
  }

  @Transactional(readOnly = true)
  public List<RoomSummaryDto> listMyRooms(UUID userId) {
    List<ChatRoomMember> memberships = chatRoomMemberRepository.findAllByIdUserId(userId);
    List<RoomSummaryDto> out = new ArrayList<>(memberships.size());

    for (ChatRoomMember m : memberships) {
      UUID roomId = m.getId().getRoomId();
      ChatRoom room =
          chatRoomRepository
              .findById(roomId)
              .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "Room not found"));

      long unread;
      if (m.getLastReadMessageId() == null) {
        unread = chatMessageRepository.countByRoomId(roomId);
      } else {
        var lastReadMessage =
            chatMessageRepository
                .findById(m.getLastReadMessageId())
                .orElse(null);
        if (lastReadMessage == null) {
          unread = chatMessageRepository.countByRoomId(roomId);
        } else {
          unread =
              chatMessageRepository.countAfter(
                  roomId, lastReadMessage.getCreatedAt(), lastReadMessage.getId());
        }
      }

      out.add(new RoomSummaryDto(roomId, room.getName(), unread));
    }

    return out;
  }

  @Transactional
  public void addMember(UUID actorUserId, UUID roomId, UUID memberUserId) {
    requireMember(roomId, actorUserId);

    if (!chatRoomRepository.existsById(roomId)) {
      throw new ApiException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND", "Room not found");
    }

    ChatRoomMemberId id = new ChatRoomMemberId(roomId, memberUserId);
    if (chatRoomMemberRepository.existsById(id)) return;

    chatRoomMemberRepository.save(
        new ChatRoomMember(id, ChatRoomMemberRole.MEMBER, Instant.now()));
  }

  @Transactional
  public void removeMember(UUID actorUserId, UUID roomId, UUID memberUserId) {
    requireMember(roomId, actorUserId);
    chatRoomMemberRepository.deleteById(new ChatRoomMemberId(roomId, memberUserId));
  }

  @Transactional(readOnly = true)
  public ChatRoomMember requireMember(UUID roomId, UUID userId) {
    return chatRoomMemberRepository
        .findByIdRoomIdAndIdUserId(roomId, userId)
        .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "NOT_A_MEMBER", "Not a member"));
  }
}

