package com.sprint.mopl.chat.adapter.web;

import com.sprint.mopl.chat.adapter.web.dto.ConversationResponse;
import com.sprint.mopl.chat.adapter.web.dto.ConversationSearchRequest;
import com.sprint.mopl.chat.application.ConversationQueryService;
import com.sprint.mopl.global.common.CursorPageResponse;
import com.sprint.mopl.global.common.CursorRequest;
import com.sprint.mopl.global.web.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "메시지")
@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationQueryService conversationQueryService;

    @Operation(summary = "대화방 검색", description = "내 대화방을 상대 이름으로 찾는다. 최근 쪽지 순이다.")
    @GetMapping
    public CursorPageResponse<ConversationResponse> getMyConversations(
            @LoginUserId UUID myId,
            @ParameterObject @Valid CursorRequest request,
            @ParameterObject @Valid ConversationSearchRequest search) {
        return conversationQueryService
                .getMyConversations(myId, search.keywordLike(), request)
                .map(ConversationResponse::from);
    }

    /** 대화가 없으면 본문이 {@code null}이다. null을 그대로 반환하면 본문이 비므로 Optional로 준다. */
    @Operation(summary = "상대와의 기존 대화 확인", description = "대화가 없으면 null이다. 대화방을 만들지 않는다.")
    @GetMapping("/with")
    public Optional<ConversationResponse> findMyConversationWith(
            @LoginUserId UUID myId, @RequestParam("userId") UUID partnerId) {
        return conversationQueryService.findMyConversationWith(myId, partnerId).map(ConversationResponse::from);
    }

    @Operation(summary = "대화방 상세", description = "내가 들어 있지 않은 대화방은 404다.")
    @GetMapping("/{conversationId}")
    public ConversationResponse getMyConversation(@LoginUserId UUID myId, @PathVariable UUID conversationId) {
        return ConversationResponse.from(conversationQueryService.getMyConversation(myId, conversationId));
    }
}
