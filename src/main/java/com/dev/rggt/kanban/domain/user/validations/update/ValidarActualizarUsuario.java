package com.dev.rggt.kanban.domain.user.validations.update;

import com.dev.rggt.kanban.domain.user.dto.ActualizarUsuarioDTO;

public interface ValidarActualizarUsuario {
    void validate(ActualizarUsuarioDTO data);
}