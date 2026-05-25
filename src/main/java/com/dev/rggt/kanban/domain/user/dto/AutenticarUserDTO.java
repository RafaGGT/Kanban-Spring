package com.dev.rggt.kanban.domain.user.dto;

import jakarta.validation.constraints.NotNull;

public record AutenticarUserDTO(
    @NotNull(message = "El nombre de usuario es obligatorio")
    String username,
    @NotNull(message = "La contraseña es obligatoria")
    String password
){}
