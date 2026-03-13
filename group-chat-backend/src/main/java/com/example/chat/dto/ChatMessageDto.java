package com.example.chat.dto;

import java.time.Instant;
import java.util.UUID;

public record ChatMessageDto(
    UUID id, UUID roomId, UUID senderId, String content, String contentType, Instant createdAt) {}

