package com.sprint.mopl.watch.adapter.infra;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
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
        try {
            return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value));
        } catch (DataAccessException e) {
            throw new MoplException(WatchErrorCode.PARTICIPATION_UNAVAILABLE, Map.of(), e);
        }
    }

    @Override
    public void cancelEntry(ViewingParticipation participation) {
        redisTemplate.delete(RedisKeys.presence(participation.userId()));
    }
}
