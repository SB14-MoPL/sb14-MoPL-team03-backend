package com.sprint.mopl.user.application.command;

public record CreateUserCommand(String email, String name, String password) {

    // 동시에 비밀번호 안 찍히게 동시 가입 대비
    @Override
    public String toString() {
        return "CreateUserCommand[password=숨김]";
    }
}
