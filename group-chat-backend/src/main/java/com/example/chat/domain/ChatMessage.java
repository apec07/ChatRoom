package com.example.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_message")
public class ChatMessage {
  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(name = "room_id", nullable = false)
  private UUID roomId;

  @Column(name = "sender_id", nullable = false)
  private UUID senderId;

  @Column(name = "content", nullable = false)
  private String content;

  @Enumerated(EnumType.STRING)
  @Column(name = "content_type", nullable = false)
  private ChatMessageContentType contentType;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected ChatMessage() {}

  public ChatMessage(
      UUID id,
      UUID roomId,
      UUID senderId,
      String content,
      ChatMessageContentType contentType,
      Instant createdAt) {
    this.id = id;
    this.roomId = roomId;
    this.senderId = senderId;
    this.content = content;
    this.contentType = contentType;
    this.createdAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public UUID getRoomId() {
    return roomId;
  }

  public UUID getSenderId() {
    return senderId;
  }

  public String getContent() {
    return content;
  }

  public ChatMessageContentType getContentType() {
    return contentType;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

