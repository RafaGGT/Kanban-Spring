package com.dev.rggt.kanban.domain.user.dto;

/**
 * DTO para responder con los tokens JWT después de autenticar un usuario.
 * Contiene tanto el token de acceso como el refresh token.
 * 
 * Este DTO es utilizado en:
 * - Login tradicional (usuario/contraseña)
 * - Login OAuth con Google
 */
public record DatosToken(
    // Token de corta duración (30 minutos) para acceder a recursos protegidos
    String tokenAcceso,
    
    // Token de larga duración (120 minutos) para renovar el tokenAcceso cuando expire
    String refreshToken,
    
    // Bandera para indicar si el usuario tiene 2FA activado (para futuras extensiones)
    Boolean a2f
) {}
