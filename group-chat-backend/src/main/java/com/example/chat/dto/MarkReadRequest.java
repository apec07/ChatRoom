package com.example.chat.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MarkReadRequest(@NotNull UUID lastReadMessageId) {}

