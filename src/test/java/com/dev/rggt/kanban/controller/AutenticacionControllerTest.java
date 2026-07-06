package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.dto.AutenticarUserDTO;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import com.dev.rggt.kanban.infra.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutenticacionControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AutenticacionController autenticacionController;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("rafael");
        usuario.setEmail("rafael@test.com");
        usuario.setPassword("hash-encriptado");
    }

    @Test
    void login_conCredencialesValidas_deberiaRetornar200ConTokens() {
        var datosLogin = new AutenticarUserDTO("rafael", "password123");

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);
        when(tokenService.generarToken(usuario)).thenReturn("access-token-fake");
        when(tokenService.generarRefreshToken(usuario)).thenReturn("refresh-token-fake");

        var response = autenticacionController.autenticarUsuario(datosLogin);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("access-token-fake", response.getBody().token());
        assertEquals("refresh-token-fake", response.getBody().refreshToken());
    }

    @Test
    void login_conCredencialesInvalidas_deberiaLanzarExcepcion() {
        var datosLogin = new AutenticarUserDTO("rafael", "password_incorrecta");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Credenciales inválidas"));

        assertThrows(BadCredentialsException.class,
                () -> autenticacionController.autenticarUsuario(datosLogin));
    }

    @Test
    void login_deberiaLlamarAlAuthenticationManagerUnaVez() {
        var datosLogin = new AutenticarUserDTO("rafael", "password123");

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(usuario);
        when(tokenService.generarToken(usuario)).thenReturn("access-token-fake");
        when(tokenService.generarRefreshToken(usuario)).thenReturn("refresh-token-fake");

        autenticacionController.autenticarUsuario(datosLogin);

        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    void actualizarToken_conRefreshTokenValido_deberiaRetornarNuevosTokens() {
        when(tokenService.verificarToken("refresh-valido")).thenReturn("1");
        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(usuario));
        when(tokenService.generarToken(usuario)).thenReturn("nuevo-access-token");
        when(tokenService.generarRefreshToken(usuario)).thenReturn("nuevo-refresh-token");

        var response = autenticacionController.actualizarToken("refresh-valido");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("nuevo-access-token", response.getBody().token());
        assertEquals("nuevo-refresh-token", response.getBody().refreshToken());
    }

    @Test
    void actualizarToken_conUsuarioInexistente_deberiaLanzarExcepcion() {
        when(tokenService.verificarToken("refresh-valido")).thenReturn("999");
        when(userRepository.findById(999L)).thenReturn(java.util.Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> autenticacionController.actualizarToken("refresh-valido"));
    }
}