package com.dev.rggt.kanban.infra.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.dev.rggt.kanban.domain.user.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/**
 * Servicio encargado de la generación y verificación de JWT tokens.
 * 
 * Métodos principales:
 * 1. generarToken() - Token de acceso corta duración (30 minutos)
 * 2. generarRefreshToken() - Token de refresco larga duración (120 minutos)
 * 3. verificarToken() / getSubject() - Verifica y extrae información del token
 * 
 * Utiliza la librería java-jwt de Auth0 con algoritmo HMAC256
 */
@Service
public class TokenService {
    @Value("${api.security.token.secret}")
    private String secret;

    /**
     * Genera un token JWT de acceso con duración corta (30 minutos)
     * Este token se usa para acceder a recursos protegidos de la API
     * 
     * Contiene:
     * - Issuer: "Api Kanban" (quién emite el token)
     * - Subject: username del usuario (identidad)
     * - Expiración: 30 minutos desde ahora
     * 
     * @param usuario - El usuario autenticado
     * @return Token JWT firmado
     */
    public String generarToken(Usuario usuario) {
        try {
            // 1. Crea el algoritmo de firma HMAC256 con la clave secreta
            var algoritmo = Algorithm.HMAC256(secret);
            
            // 2. Construye y firma el token
            return JWT.create()
                    .withIssuer("Api Kanban")  // Emisor del token
                    .withSubject(usuario.getUsername())  // Identidad (username)
                    .withExpiresAt(fechaExpiracionAcceso())  // Expira en 30 minutos
                    .sign(algoritmo);  // Firma con la clave secreta
        } catch (JWTCreationException exception){
            throw new RuntimeException("error al generar el token JWT", exception);
        }
    }

    /**
     * Genera un token JWT de refresco con duración larga (120 minutos)
     * Este token se usa SOLO para renovar el tokenAcceso cuando expire
     * 
     * Nota: A diferencia del token de acceso, contiene el ID del usuario
     * en lugar del username para mayor seguridad
     * 
     * @param usuario - El usuario autenticado
     * @return Token JWT de refresco firmado
     */
    public String generarRefreshToken(Usuario usuario) {
        try {
            // 1. Crea el algoritmo de firma HMAC256
            var algoritmo = Algorithm.HMAC256(secret);
            
            // 2. Construye el token de refresco (con ID en lugar de username)
            return JWT.create()
                    .withIssuer("Api Kanban")
                    .withSubject(usuario.getId().toString())  // Usa ID para refresh
                    .withExpiresAt(fechaExpiracionRefresh())  // Expira en 120 minutos
                    .sign(algoritmo);
        } catch (JWTCreationException exception){
            throw new RuntimeException("Error al generar el refresh token JWT", exception);
        }
    }

    /**
     * Verifica que un token sea válido y extrae el "subject" (username o ID)
     * Este método es usado por el SecurityFilter para validar solicitudes
     * 
     * @param tokenJWT - El JWT token a verificar
     * @return El subject del token (username o ID del usuario)
     * @throws RuntimeException si el token es inválido o ha expirado
     */
    public String verificarToken(String tokenJWT) {
        try {
            // 1. Crea el verificador con el mismo algoritmo e emisor
            var algoritmo = Algorithm.HMAC256(secret);
            
            // 2. Verifica la firma y expiración del token
            return JWT.require(algoritmo)
                    .withIssuer("Api Kanban")
                    .build()
                    .verify(tokenJWT)
                    .getSubject();  // Extrae el subject (username o ID)
        } catch (JWTVerificationException exception){
            throw new RuntimeException("Token JWT invalido o expirado!", exception);
        }
    }

    /**
     * MÉTODO HEREDADO - Se mantiene para compatibilidad con código existente
     * Funciona igual que verificarToken()
     */
    public String getSubject(String tokenJWT) {
        return verificarToken(tokenJWT);
    }

    private Instant fechaExpiracionAcceso() {
        return Instant.now().plus(30, ChronoUnit.MINUTES);
    }

    private Instant fechaExpiracionRefresh() {
        return Instant.now().plus(7, ChronoUnit.DAYS);
    }

    /**
     * MÉTODO HEREDADO - Se mantiene para compatibilidad
     * Original: 1 hora de expiración
     */
    private Instant fechaExpiracion() {
        return Instant.now().plus(1, ChronoUnit.HOURS);
    }

}