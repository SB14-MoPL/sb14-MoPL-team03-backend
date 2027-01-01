package com.sprint.mopl.watch.adapter.infra;

import com.sprint.mopl.global.common.RedisKeys;
import com.sprint.mopl.global.exception.MoplException;
import com.sprint.mopl.watch.application.required.ViewingParticipationStorePort;
import com.sprint.mopl.watch.domain.ViewingParticipation;
import com.sprint.mopl.watch.domain.WatchErrorCode;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

@Repository
@RequiredArgsConstructor
public class RedisViewingParticipationStore implements ViewingParticipationStorePort {

    private static final RedisScript<Boolean> ENTER = RedisScript.of("""
            if redis.call('EXISTS', KEYS[1]) == 1 then
                return 0
            end
            redis.call('HSET', KEYS[2], ARGV[1], ARGV[2])
            redis.call('SET', KEYS[1], ARGV[2])
            return 1
            """, Boolean.class);

    private final StringRedisTemplate redisTemplate;
    private final JsonMapper jsonMapper;

    @Override
    public boolean enter(ViewingParticipation participation) {
        List<String> keys =
                List.of(RedisKeys.presence(participation.userId()), RedisKeys.members(participation.roomId()));
        String userId = participation.userId().toString();
        String value = jsonMapper.writeValueAsString(participation);
        try {
            return Boolean.TRUE.equals(redisTemplate.execute(ENTER, keys, userId, value));
        } catch (DataAccessException e) {
            throw new MoplException(WatchErrorCode.PARTICIPATION_UNAVAILABLE, Map.of(), e);
        }
    }

    @Override
    public void cancelEntry(ViewingParticipation participation) {
        redisTemplate.delete(RedisKeys.presence(participation.userId()));
        redisTemplate
                .opsForHash()
                .delete(
                        RedisKeys.members(participation.roomId()),
                        participation.userId().toString());
    }
}
