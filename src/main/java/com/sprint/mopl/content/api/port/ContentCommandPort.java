package com.sprint.mopl.content.api.port;

import java.util.UUID;

/** 다른 모듈에 공개하는 작품 변경 기능. */
public interface ContentCommandPort {

    /** 작품을 논리 삭제하고 리뷰를 함께 숨긴다. 플레이리스트와 시청룸은 삭제 이벤트를 받아 각자 처리한다. */
    void delete(UUID contentId);
}
