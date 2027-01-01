package com.sprint.mopl.content.api.port;

import com.sprint.mopl.content.application.dto.ContentDetailDto;
import com.sprint.mopl.content.application.dto.ContentDto;
import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import java.util.UUID;

public interface ContentQueryPort {
    ContentDetailDto getContent(UUID contentId);

    CursorPageResponse<ContentDto> getContents(CursorRequest cursorRequest, ContentSearchRequest searchRequest);
}
