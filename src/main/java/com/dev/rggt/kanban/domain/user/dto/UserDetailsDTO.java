package com.dev.rggt.kanban.domain.user.dto;

import com.dev.rggt.kanban.domain.user.Usuario;

public record UserDetailsDTO(Long id,
                             String username,
                             String email) {
    public UserDetailsDTO(Usuario usuario) {
        this(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getEmail()
        );
    }
}
