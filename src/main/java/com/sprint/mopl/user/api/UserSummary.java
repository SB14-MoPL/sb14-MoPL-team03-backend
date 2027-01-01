package com.sprint.mopl.user.api;

import java.util.UUID;

public record UserSummary(UUID id, String name, String profileImageUrl) {}
