package com.sprint.mopl.watch.application.command;

import java.util.UUID;

public record CreateWatchRoomCommand(UUID hostId, UUID contentId, String title, UUID connectionId) {}
