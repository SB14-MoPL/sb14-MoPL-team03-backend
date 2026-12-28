package com.sprint.mopl.content.api.port;

import com.sprint.mopl.content.api.ContentSummary;
import java.util.UUID;

/** 다른 모듈에 공개하는 작품 조회 기능. */
public interface ContentQueryPort {

    /** 삭제되지 않은 작품의 요약을 조회한다. 없으면 예외를 던진다. */
    ContentSummary getSummary(UUID contentId);
}
