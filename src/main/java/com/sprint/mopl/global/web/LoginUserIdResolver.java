package com.sprint.mopl.global.web;

import com.sprint.mopl.global.exception.CommonErrorCode;
import com.sprint.mopl.global.exception.MoplException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * {@link LoginUserId}에 넣을 회원 ID를 찾는다.
 *
 * <p>TODO #8: 지금은 로그인이 없어 요청 헤더의 값을 그대로 믿는다. 누구나 남의 ID를 넣을 수 있으므로 로컬과 테스트에서만 허용하고,
 * 그 밖의 환경은 모두 401로 거절한다. 운영 프로필이 함께 켜져 있어도 거절한다.
 *
 * <p>로그인이 구현되면 {@link #findLoginUserId}를 로그인 정보에서 꺼내도록 바꾼다.
 */
@Component
@RequiredArgsConstructor
public class LoginUserIdResolver implements HandlerMethodArgumentResolver {

    static final String TEMPORARY_HEADER = "X-User-Id";
    private static final Profiles TEMPORARY_HEADER_ALLOWED = Profiles.of("(local | test) & !prod");

    private final Environment environment;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(LoginUserId.class) && UUID.class.equals(parameter.getParameterType());
    }

    @Override
    public UUID resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest request,
            WebDataBinderFactory binderFactory) {
        return findLoginUserId(request);
    }

    private UUID findLoginUserId(NativeWebRequest request) {
        String userId = request.getHeader(TEMPORARY_HEADER);
        if (userId == null || !environment.acceptsProfiles(TEMPORARY_HEADER_ALLOWED)) {
            throw new MoplException(CommonErrorCode.UNAUTHORIZED);
        }
        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            throw new MoplException(CommonErrorCode.UNAUTHORIZED);
        }
    }
}
