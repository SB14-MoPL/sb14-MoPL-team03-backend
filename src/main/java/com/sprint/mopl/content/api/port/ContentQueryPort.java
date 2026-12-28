package com.sprint.mopl.content.api.port;

import com.sprint.mopl.content.application.dto.ContentDto;
import java.util.UUID;

public interface ContentQueryPort {
    ContentDto getContent(UUID contentId);
}
