package com.dev.rggt.kanban.domain.user.dto;

public record CreateUserDTO(
        String username,
        String password,
        String email
) {
}
