package com.sprint.mopl.follow.api.event;

import java.util.UUID;

/**
 * 새 팔로우가 생겼다.
 *
 * <p>저장하는 트랜잭션 안에서 발행하므로, 받는 쪽은 커밋된 뒤에 처리한다({@code @TransactionalEventListener}).
 *
 * @param eventId 사건 ID. 팔로우 ID와 같아서, 같은 사건이 두 번 와도 한 번만 처리할 수 있다.
 * @param followerId 팔로우한 회원
 * @param followeeId 팔로우를 받은 회원
 */
public record FollowCreatedEvent(UUID eventId, UUID followerId, UUID followeeId) {}
