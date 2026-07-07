package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import com.dev.rggt.kanban.infra.service.LoginGoogleService;
import com.dev.rggt.kanban.infra.service.TokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/login/google")
public class LoginGoogleController {

    private final LoginGoogleService loginGoogleService;
    private final UserRepository usuarioRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.frontend.url}")
    private String frontendBaseUrl;

    public LoginGoogleController(
            LoginGoogleService loginGoogleService,
            UserRepository usuarioRepository,
            TokenService tokenService,
            PasswordEncoder passwordEncoder) {
        this.loginGoogleService = loginGoogleService;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<Void> redireccionarGoogle() {
        var headers = new HttpHeaders();
        headers.setLocation(URI.create(this.loginGoogleService.generarUrl()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/autorizado")
    public ResponseEntity<Void> autenticarUsuarioOAuth(@RequestParam String code) {
        var email = this.loginGoogleService.obtenerEmail(code);
        var usuarioDetails = this.usuarioRepository.findByEmail(email);

        Usuario usuario;
        if (usuarioDetails == null) {
            usuario = new Usuario();
            usuario.setUsername(email.split("@")[0]);
            usuario.setEmail(email);
            usuario.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            usuarioRepository.save(usuario);
        } else {
            usuario = (Usuario) usuarioDetails;
        }

        var accessToken = tokenService.generarToken(usuario);
        var refreshToken = tokenService.generarRefreshToken(usuario);
        var username = usuario.getUsername();

        var frontendUrl = frontendBaseUrl + "/oauth/callback" +
                "?token=" + accessToken +
                "&refreshToken=" + refreshToken +
                "&username=" + username;

        var headers = new HttpHeaders();
        headers.setLocation(URI.create(frontendUrl));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }
}
