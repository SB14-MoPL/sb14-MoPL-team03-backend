package com.sprint.mopl.follow.adapter.web;

import com.sprint.mopl.follow.adapter.web.dto.FollowRequest;
import com.sprint.mopl.follow.adapter.web.dto.FollowResponse;
import com.sprint.mopl.follow.application.FollowApplicationService;
import com.sprint.mopl.follow.application.FollowCommandService;
import com.sprint.mopl.follow.application.FollowQueryService;
import com.sprint.mopl.global.web.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "팔로우")
@RestController
@RequestMapping("/api/follows")
@RequiredArgsConstructor
public class FollowController {

    private final FollowQueryService followQueryService;
    private final FollowApplicationService followApplicationService;
    private final FollowCommandService followCommandService;

    @Operation(summary = "팔로워 수")
    @GetMapping("/count")
    public long countFollowers(@LoginUserId UUID userId, @RequestParam UUID followeeId) {
        return followQueryService.countFollowers(followeeId);
    }

    @Operation(summary = "팔로우 수")
    @GetMapping("/following-count")
    public long countFollowings(@LoginUserId UUID userId, @RequestParam UUID followerId) {
        return followQueryService.countFollowings(followerId);
    }

    /** 관계가 없으면 본문이 {@code null}이다. null을 그대로 반환하면 본문이 비므로 Optional로 준다. */
    @Operation(summary = "내 팔로우 관계 확인", description = "관계가 없으면 null이다.")
    @GetMapping("/followed-by-me")
    public Optional<FollowResponse> findMyFollow(@LoginUserId UUID userId, @RequestParam UUID followeeId) {
        return followQueryService.findMyFollow(userId, followeeId).map(FollowResponse::from);
    }

    @Operation(summary = "회원 팔로우")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FollowResponse follow(@LoginUserId UUID userId, @RequestBody @Valid FollowRequest request) {
        return FollowResponse.from(followApplicationService.follow(userId, request.followeeId()));
    }

    @Operation(summary = "팔로우 취소", description = "내가 시작한 팔로우만 취소한다.")
    @DeleteMapping("/{followId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(@LoginUserId UUID userId, @PathVariable UUID followId) {
        followCommandService.unfollow(userId, followId);
    }
}
