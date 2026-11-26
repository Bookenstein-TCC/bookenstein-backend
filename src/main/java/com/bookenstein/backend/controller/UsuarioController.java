package com.bookenstein.backend.controller;

import com.bookenstein.backend.dto.PerfilResponse;
import com.bookenstein.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public PerfilResponse consultarPerfil(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.consultarPerfil(jwt.getSubject());
    }
}
