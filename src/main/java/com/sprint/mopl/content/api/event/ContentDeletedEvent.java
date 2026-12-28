package com.sprint.mopl.content.api.event;

import java.util.UUID;

/** 작품이 삭제됐다. */
public record ContentDeletedEvent(UUID contentId) {}
