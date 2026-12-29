package com.sprint.mopl.global.web;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 컨트롤러에서 로그인한 회원의 ID를 받는다. 로그인하지 않았으면 401이다.
 *
 * <pre>{@code
 * public FollowResponse follow(@LoginUserId UUID userId, ...) { ... }
 * }</pre>
 */
// TODO #8: 로그인이 구현되면 @Parameter를 (hidden = true)로 바꿔 Swagger에서 숨긴다.
@Parameter(name = LoginUserIdResolver.TEMPORARY_HEADER, in = ParameterIn.HEADER, description = "로그인 구현 전 임시 회원 ID")
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginUserId {}
