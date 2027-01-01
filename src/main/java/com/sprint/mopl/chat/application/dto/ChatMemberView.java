package com.sprint.mopl.chat.application.dto;

import java.util.UUID;

/** 대화에 보여줄 회원의 이름과 사진. */
public record ChatMemberView(UUID id, String name, String profileImageUrl) {}
