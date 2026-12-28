package com.sprint.mopl.content.api.port;

import com.sprint.mopl.content.application.dto.ContentDetailDto;
import java.util.UUID;

public interface ContentQueryPort {
    ContentDetailDto getContent(UUID contentId);
}
