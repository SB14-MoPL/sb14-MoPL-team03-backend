package com.sprint.mopl.content.adapter.infra;

import com.sprint.mopl.content.application.dto.ContentSearchRequest;
import com.sprint.mopl.content.domain.Content;
import com.sprint.mopl.global.common.CursorRequest;
import java.util.List;

public interface ContentRepositoryCustom {
    List<Content> searchContents(CursorRequest cursorRequest, ContentSearchRequest searchRequest);

    long countContents(ContentSearchRequest searchRequest);
}
