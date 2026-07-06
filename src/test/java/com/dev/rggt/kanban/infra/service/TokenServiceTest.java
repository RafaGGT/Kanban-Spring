package com.dev.rggt.kanban.infra.service;

import com.dev.rggt.kanban.domain.user.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private TokenService tokenService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // @Value no funciona fuera de un contexto Spring, lo seteamos manualmente
        ReflectionTestUtils.setField(tokenService, "secret", "clave-secreta-de-prueba");

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("rafael");
        usuario.setEmail("rafael@test.com");
        usuario.setPassword("password123");
    }

    @Test
    void generarToken_deberiaCrearTokenValido() {
        String token = tokenService.generarToken(usuario);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        // Un JWT tiene 3 partes separadas por puntos: header.payload.signature
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void generarToken_subjectDeberiaSerElUsername() {
        String token = tokenService.generarToken(usuario);
        String subject = tokenService.getSubject(token);

        assertEquals("rafael", subject);
    }

    @Test
    void generarRefreshToken_subjectDeberiaSerElId() {
        String refreshToken = tokenService.generarRefreshToken(usuario);
        String subject = tokenService.getSubject(refreshToken);

        assertEquals("1", subject);
    }

    @Test
    void generarRefreshToken_deberiaSerDiferenteAlTokenDeAcceso() {
        String accessToken = tokenService.generarToken(usuario);
        String refreshToken = tokenService.generarRefreshToken(usuario);

        assertNotEquals(accessToken, refreshToken);
    }

    @Test
    void getSubject_conTokenInvalido_deberiaLanzarExcepcion() {
        String tokenInvalido = "esto.no.es.un.token.valido";

        assertThrows(RuntimeException.class, () -> tokenService.getSubject(tokenInvalido));
    }

    @Test
    void getSubject_conTokenManipulado_deberiaLanzarExcepcion() {
        String token = tokenService.generarToken(usuario);
        // Cambiamos un caracter de la firma para invalidar el token
        String tokenManipulado = token.substring(0, token.length() - 5) + "XXXXX";

        assertThrows(RuntimeException.class, () -> tokenService.getSubject(tokenManipulado));
    }

    @Test
    void verificarToken_deberiaFuncionarIgualQueGetSubject() {
        String refreshToken = tokenService.generarRefreshToken(usuario);

        String subject1 = tokenService.getSubject(refreshToken);
        String subject2 = tokenService.verificarToken(refreshToken);

        assertEquals(subject1, subject2);
    }
}