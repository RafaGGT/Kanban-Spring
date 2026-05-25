package com.dev.rggt.kanban.domain.user.validations.create;

import com.dev.rggt.kanban.domain.user.dto.CreateUserDTO;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UsuarioDuplicado implements ValidarCrearUsuario{
    @Autowired
    private UserRepository repository;

    @Override
    public void validate(CreateUserDTO data) {
        var usuarioDuplicado = repository.findByUsername(data.username());
        if(usuarioDuplicado != null){
            throw new ValidationException("Este usuario ya existe.");
        }

        var emailDuplicado = repository.findByEmail(data.email());
        if(emailDuplicado != null){
            throw new ValidationException("Este email ya existe.");
        }
    }
}