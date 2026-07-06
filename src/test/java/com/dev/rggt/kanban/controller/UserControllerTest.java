package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.dto.ActualizarUsuarioDTO;
import com.dev.rggt.kanban.domain.user.dto.CreateUserDTO;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import com.dev.rggt.kanban.domain.user.validations.create.ValidarCrearUsuario;
import com.dev.rggt.kanban.domain.user.validations.update.ValidarActualizarUsuario;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserController userController;

    private Usuario usuario;
    private UriComponentsBuilder uriBuilder;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("rafael");
        usuario.setEmail("rafael@test.com");
        usuario.setPassword("hash-encriptado");

        uriBuilder = UriComponentsBuilder.newInstance();

        // Los validadores se inyectan como List<...>, los seteamos vacíos por defecto
        userController.crearValidador = List.of();
        userController.actualizarValidador = List.of();
    }

    // --- POST /registro ---

    @Test
    void registrar_conDatosValidos_deberiaRetornar201() {
        var datos = new CreateUserDTO("rafael", "password123", "rafael@test.com");

        when(passwordEncoder.encode("password123")).thenReturn("hash-encriptado");
        // simulamos que el repository asigna un id al guardar
        doAnswer(invocation -> null).when(usuarioRepository).save(any(Usuario.class));

        var response = userController.registrar(datos, uriBuilder);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("rafael", response.getBody().username());
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void registrar_deberiaEncriptarLaContrasena() {
        var datos = new CreateUserDTO("rafael", "password123", "rafael@test.com");
        when(passwordEncoder.encode("password123")).thenReturn("hash-encriptado");

        userController.registrar(datos, uriBuilder);

        verify(passwordEncoder, times(1)).encode("password123");
    }

    @Test
    void registrar_conUsuarioDuplicado_deberiaLanzarExcepcion() {
        var datos = new CreateUserDTO("rafael", "password123", "rafael@test.com");

        ValidarCrearUsuario validadorQueFalla = data -> {
            throw new ValidationException("Este usuario ya existe.");
        };
        userController.crearValidador = List.of(validadorQueFalla);

        assertThrows(ValidationException.class,
                () -> userController.registrar(datos, uriBuilder));

        // No debería llegar a guardar si el validador falla
        verify(usuarioRepository, never()).save(any());
    }

    // --- GET /usuario/{username} ---

    @Test
    void obtenerUsuario_existente_deberiaRetornar200() {
        when(usuarioRepository.findByUsername("rafael")).thenReturn(usuario);

        var response = userController.obtenerUsuario("rafael");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("rafael", response.getBody().username());
        assertEquals("rafael@test.com", response.getBody().email());
    }

    @Test
    void obtenerUsuario_inexistente_deberiaRetornar404() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        var response = userController.obtenerUsuario("noexiste");

        assertEquals(404, response.getStatusCode().value());
    }

    // --- PUT /modificar/{username} ---

    @Test
    void actualizarUsuario_existente_deberiaActualizarEmailYUsername() {
        var datos = new ActualizarUsuarioDTO("rafael_nuevo", "nuevo@test.com");
        when(usuarioRepository.findByUsername("rafael")).thenReturn(usuario);

        var response = userController.actualizarUsuario(datos, "rafael");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("rafael_nuevo", usuario.getUsername());
        assertEquals("nuevo@test.com", usuario.getEmail());
    }

    @Test
    void actualizarUsuario_conCamposNull_noDeberiaModificarlos() {
        var datos = new ActualizarUsuarioDTO(null, null);
        when(usuarioRepository.findByUsername("rafael")).thenReturn(usuario);

        userController.actualizarUsuario(datos, "rafael");

        // Los valores originales se mantienen porque los campos del DTO eran null
        assertEquals("rafael", usuario.getUsername());
        assertEquals("rafael@test.com", usuario.getEmail());
    }

    @Test
    void actualizarUsuario_inexistente_deberiaRetornar404() {
        var datos = new ActualizarUsuarioDTO("nuevo", "nuevo@test.com");
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        var response = userController.actualizarUsuario(datos, "noexiste");

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void actualizarUsuario_conEmailDuplicado_deberiaLanzarExcepcion() {
        var datos = new ActualizarUsuarioDTO(null, "duplicado@test.com");

        ValidarActualizarUsuario validadorQueFalla = data -> {
            throw new ValidationException("Este email ya esta en uso");
        };
        userController.actualizarValidador = List.of(validadorQueFalla);

        assertThrows(ValidationException.class,
                () -> userController.actualizarUsuario(datos, "rafael"));
    }

    // --- DELETE /eliminar/{username} ---

    @Test
    void eliminarUsuario_existente_deberiaRetornar204() {
        when(usuarioRepository.findByUsername("rafael")).thenReturn(usuario);

        var response = userController.eliminarUsuario("rafael");

        assertEquals(204, response.getStatusCode().value());
        verify(usuarioRepository, times(1)).delete(usuario);
    }

    @Test
    void eliminarUsuario_inexistente_deberiaRetornar404() {
        when(usuarioRepository.findByUsername("noexiste")).thenReturn(null);

        var response = userController.eliminarUsuario("noexiste");

        assertEquals(404, response.getStatusCode().value());
        verify(usuarioRepository, never()).delete(any());
    }
}