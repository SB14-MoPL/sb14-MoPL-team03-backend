package com.sprint.mopl.user.adapter.web.dto;

import com.sprint.mopl.user.adapter.web.dto.validation.ValidPassword;
import com.sprint.mopl.user.application.command.CreateUserCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank(message = "이름을 입력해 주세요.")
        // 이모지도 1자로 셈
        @Pattern(regexp = "(?s).{2,20}", message = "이름은 2~20자로 입력해 주세요.")
        String name,

        @NotBlank(message = "이메일을 입력해 주세요.")
        @Email(message = "이메일 형식이 올바르지 않습니다.")
        @Size(min = 3, max = 254, message = "이메일은 3~254자로 입력해 주세요.")
        String email,

        @NotBlank(message = "비밀번호를 입력해 주세요.") @ValidPassword String password) {

    public CreateUserCommand toCommand() {
        return new CreateUserCommand(email, name, password);
    }

    // 로그에 비밀번호가 안 남음
    @Override
    public String toString() {
        return "UserCreateRequest[password=숨김]";
    }
}
