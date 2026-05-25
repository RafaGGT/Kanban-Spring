package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.dto.ActualizarUsuarioDTO;
import com.dev.rggt.kanban.domain.user.dto.CreateUserDTO;
import com.dev.rggt.kanban.domain.user.dto.UserDetailsDTO;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import com.dev.rggt.kanban.domain.user.validations.create.ValidarCrearUsuario;
import com.dev.rggt.kanban.domain.user.validations.update.ValidarActualizarUsuario;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@RestController
@RequestMapping("/")
public class UserController {
    @Autowired
    private UserRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    List<ValidarCrearUsuario> crearValidador;
    @Autowired
    List<ValidarActualizarUsuario> actualizarValidador;


    @Transactional
    @PostMapping("/registro")
    public ResponseEntity<UserDetailsDTO> registrar(@RequestBody @Valid CreateUserDTO datos, UriComponentsBuilder uriComponentsBuilder){
        crearValidador.forEach(v -> v.validate(datos));

        var contrasenaCodificada = passwordEncoder.encode(datos.password());
        var usuario = new Usuario(datos, contrasenaCodificada);
        usuarioRepository.save(usuario);

        var uri = uriComponentsBuilder.path("/registro/{id}")
                .buildAndExpand(usuario.getId())
                .toUri();
        return ResponseEntity.created(uri).body(new UserDetailsDTO(usuario));
    }

    @GetMapping("/usuario/{username}")
    public ResponseEntity<UserDetailsDTO> obtenerUsuario(@PathVariable String username) {
        var usuarioEncontrado = usuarioRepository.findByUsername(username);

        if (usuarioEncontrado == null) {
            return ResponseEntity.notFound().build();
        }

        var usuario = (Usuario) usuarioEncontrado;
        return ResponseEntity.ok(new UserDetailsDTO(usuario));
    }

    @PutMapping("/modificar/{username}")
    @Transactional
    public ResponseEntity<UserDetailsDTO> actualizarUsuario(
            @RequestBody @Valid ActualizarUsuarioDTO actualizarUsuarioDTO,
            @PathVariable String username) {
        actualizarValidador.forEach(v -> v.validate(actualizarUsuarioDTO));

        var usuarioEncontrado = usuarioRepository.findByUsername(username);

        if (usuarioEncontrado == null) {
            return ResponseEntity.notFound().build();
        }

        var usuario = (Usuario) usuarioEncontrado;

        if (actualizarUsuarioDTO.nombre() != null) {
            usuario.setUsername(actualizarUsuarioDTO.nombre());
        }

        if (actualizarUsuarioDTO.email() != null) {
            usuario.setEmail(actualizarUsuarioDTO.email());
        }

        return ResponseEntity.ok(new UserDetailsDTO(usuario));
    }

    @DeleteMapping("/eliminar/{username}")
    @Transactional
    public ResponseEntity<Void> eliminarUsuario(@PathVariable String username) {
        var usuarioEncontrado = usuarioRepository.findByUsername(username);

        if (usuarioEncontrado == null) {
            return ResponseEntity.notFound().build();
        }

        usuarioRepository.delete((Usuario) usuarioEncontrado);
        return ResponseEntity.noContent().build();
    }


}
