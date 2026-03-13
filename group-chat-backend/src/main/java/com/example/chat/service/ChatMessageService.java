package com.example.chat.service;

import com.example.chat.domain.ChatMessage;
import com.example.chat.domain.ChatMessageContentType;
import com.example.chat.dto.ChatMessageDto;
import com.example.chat.error.ApiException;
import com.example.chat.repo.ChatMessageRepository;
import com.example.chat.repo.ChatRoomMemberRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatMessageService {
  private final ChatMessageRepository chatMessageRepository;
  private final ChatRoomMemberRepository chatRoomMemberRepository;

  public ChatMessageService(
      ChatMessageRepository chatMessageRepository, ChatRoomMemberRepository chatRoomMemberRepository) {
    this.chatMessageRepository = chatMessageRepository;
    this.chatRoomMemberRepository = chatRoomMemberRepository;
  }

  @Transactional
  public ChatMessageDto send(UUID roomId, UUID senderId, String content) {
    if (!chatRoomMemberRepository.existsByIdRoomIdAndIdUserId(roomId, senderId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "NOT_A_MEMBER", "Not a member");
    }
    ChatMessage message =
        new ChatMessage(
            UUID.randomUUID(),
            roomId,
            senderId,
            content,
            ChatMessageContentType.TEXT,
            Instant.now());
    chatMessageRepository.save(message);
    return toDto(message);
  }

  @Transactional(readOnly = true)
  public List<ChatMessageDto> history(
      UUID roomId, UUID userId, int limit, Instant beforeCreatedAt, UUID beforeId) {
    if (!chatRoomMemberRepository.existsByIdRoomIdAndIdUserId(roomId, userId)) {
      throw new ApiException(HttpStatus.FORBIDDEN, "NOT_A_MEMBER", "Not a member");
    }

    int safeLimit = Math.min(Math.max(limit, 1), 100);
    var pageable = PageRequest.of(0, safeLimit);
    List<ChatMessage> messages;
    if (beforeCreatedAt == null || beforeId == null) {
      messages = chatMessageRepository.findLatest(roomId, pageable);
    } else {
      messages = chatMessageRepository.findBefore(roomId, beforeCreatedAt, beforeId, pageable);
    }

    return messages.stream().map(this::toDto).toList();
  }

  @Transactional
  public void markRead(UUID roomId, UUID userId, UUID lastReadMessageId) {
    var member =
        chatRoomMemberRepository
            .findByIdRoomIdAndIdUserId(roomId, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "NOT_A_MEMBER", "Not a member"));

    ChatMessage msg =
        chatMessageRepository
            .findById(lastReadMessageId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MESSAGE_NOT_FOUND", "Message not found"));
    if (!msg.getRoomId().equals(roomId)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_MESSAGE", "Message not in this room");
    }

    member.setLastReadMessageId(lastReadMessageId);
    chatRoomMemberRepository.save(member);
  }

  @Transactional(readOnly = true)
  public long unreadCount(UUID roomId, UUID userId) {
    var member =
        chatRoomMemberRepository
            .findByIdRoomIdAndIdUserId(roomId, userId)
            .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "NOT_A_MEMBER", "Not a member"));

    if (member.getLastReadMessageId() == null) {
      return chatMessageRepository.countByRoomId(roomId);
    }

    ChatMessage lastRead = chatMessageRepository.findById(member.getLastReadMessageId()).orElse(null);
    if (lastRead == null) return chatMessageRepository.countByRoomId(roomId);
    return chatMessageRepository.countAfter(roomId, lastRead.getCreatedAt(), lastRead.getId());
  }

  private ChatMessageDto toDto(ChatMessage m) {
    return new ChatMessageDto(
        m.getId(), m.getRoomId(), m.getSenderId(), m.getContent(), m.getContentType().name(), m.getCreatedAt());
  }
}

