package com.sprint.mopl.watch.adapter.infra;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
@RequiredArgsConstructor
public class RedisViewingParticipationStore implements ViewingParticipationStorePort {

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    @Override
    public boolean enter(ViewingParticipation participation) {
        String key = RedisKeys.presence(participation.userId());
        String value = jsonMapper.writeValueAsString(participation);
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value));
    }
}
