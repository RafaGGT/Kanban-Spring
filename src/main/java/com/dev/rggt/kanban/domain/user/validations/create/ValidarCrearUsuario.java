package com.dev.rggt.kanban.domain.user.validations.create;

import com.dev.rggt.kanban.domain.user.dto.CreateUserDTO;

public interface ValidarCrearUsuario {
    void validate(CreateUserDTO data);
}
