package com.example.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_room_member")
public class ChatRoomMember {
  @EmbeddedId
  private ChatRoomMemberId id;

  @Enumerated(EnumType.STRING)
  @Column(name = "role", nullable = false)
  private ChatRoomMemberRole role;

  @Column(name = "joined_at", nullable = false)
  private Instant joinedAt;

  @Column(name = "last_read_message_id")
  private UUID lastReadMessageId;

  protected ChatRoomMember() {}

  public ChatRoomMember(ChatRoomMemberId id, ChatRoomMemberRole role, Instant joinedAt) {
    this.id = id;
    this.role = role;
    this.joinedAt = joinedAt;
  }

  public ChatRoomMemberId getId() {
    return id;
  }

  public ChatRoomMemberRole getRole() {
    return role;
  }

  public Instant getJoinedAt() {
    return joinedAt;
  }

  public UUID getLastReadMessageId() {
    return lastReadMessageId;
  }

  public void setLastReadMessageId(UUID lastReadMessageId) {
    this.lastReadMessageId = lastReadMessageId;
  }
}

