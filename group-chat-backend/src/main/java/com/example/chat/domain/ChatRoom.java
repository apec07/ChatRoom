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
@Table(name = "chat_room")
public class ChatRoom {
  @Id
  @Column(name = "id", nullable = false)
  private UUID id;

  @Enumerated(EnumType.STRING)
  @Column(name = "type", nullable = false)
  private ChatRoomType type;

  @Column(name = "name")
  private String name;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected ChatRoom() {}

  public ChatRoom(UUID id, ChatRoomType type, String name, Instant createdAt) {
    this.id = id;
    this.type = type;
    this.name = name;
    this.createdAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public ChatRoomType getType() {
    return type;
  }

  public String getName() {
    return name;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}

