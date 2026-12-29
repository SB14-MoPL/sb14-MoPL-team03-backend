package com.sprint.mopl.user.adapter.web;

import com.sprint.mopl.user.adapter.web.dto.UserCreateRequest;
import com.sprint.mopl.user.adapter.web.dto.UserResponse;
import com.sprint.mopl.user.application.UserCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserCommandService userCommandService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserCreateRequest request) {
        return UserResponse.from(userCommandService.create(request.toCommand()));
    }
}
