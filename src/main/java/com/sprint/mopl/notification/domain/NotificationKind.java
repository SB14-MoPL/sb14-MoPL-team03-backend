package com.sprint.mopl.notification.domain;

/** 알림 종류. DB와 API에 이름을 그대로 쓴다. */
public enum NotificationKind {
    /** 권한 변경 */
    ROLE,
    /** 내 플레이리스트의 새 구독 */
    SUBSCRIBE,
    /** 구독한 플레이리스트에 영상 추가 */
    VIDEO,
    /** 팔로우한 회원의 플레이리스트 생성 */
    PLAYLIST,
    /** 팔로우한 회원의 시청룸 개설 */
    ROOM,
    /** 새 팔로워 */
    FOLLOW,
    /** 새 DM */
    DM
}
