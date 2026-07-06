package com.dev.rggt.kanban.controller;

import com.dev.rggt.kanban.domain.user.Usuario;
import com.dev.rggt.kanban.domain.user.dto.AutenticarUserDTO;
import com.dev.rggt.kanban.domain.user.repository.UserRepository;
import com.dev.rggt.kanban.infra.security.DatosJWTToken;
import com.dev.rggt.kanban.infra.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/login")
public class AutenticacionController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<DatosJWTToken> autenticarUsuario(
            @RequestBody @Valid AutenticarUserDTO datosAutenticacionUsuario) {
        Authentication authToken = new UsernamePasswordAuthenticationToken(
                datosAutenticacionUsuario.username(),
                datosAutenticacionUsuario.password());
        var usuarioAutenticado = authenticationManager.authenticate(authToken);
        var usuario = (Usuario) usuarioAutenticado.getPrincipal();

        var accessToken = tokenService.generarToken(usuario);
        var refreshToken = tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosJWTToken(accessToken, refreshToken));
    }

    // El frontend llama a este endpoint cuando el access token expira (recibe 401)
    @PostMapping("/actualizar-token")
    public ResponseEntity<DatosJWTToken> actualizarToken(@RequestBody String refreshToken) {
        var idUsuario = Long.valueOf(tokenService.verificarToken(refreshToken));
        var usuario = (Usuario) userRepository.findById(idUsuario).orElseThrow();

        var nuevoAccessToken = tokenService.generarToken(usuario);
        var nuevoRefreshToken = tokenService.generarRefreshToken(usuario);

        return ResponseEntity.ok(new DatosJWTToken(nuevoAccessToken, nuevoRefreshToken));
    }
}