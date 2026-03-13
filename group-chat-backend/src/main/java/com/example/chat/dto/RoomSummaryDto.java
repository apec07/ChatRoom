package com.example.chat.dto;

import java.util.UUID;

public record RoomSummaryDto(UUID roomId, String name, long unreadCount) {}

