package com.sprint.mopl.chat.application.dto;

import java.time.Instant;
import java.util.UUID;

/** 쪽지 한 건. */
public record DirectMessageView(UUID id, UUID conversationId, UUID senderId, String body, Instant createdAt) {}
