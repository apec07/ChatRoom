package com.example.chat.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRoomRequest(@NotBlank String name) {}

