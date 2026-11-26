package com.bookenstein.backend.controller;

import com.bookenstein.backend.dto.AlterarSenhaRequest;
import com.bookenstein.backend.dto.AtualizarPerfilRequest;
import com.bookenstein.backend.dto.PerfilResponse;
import com.bookenstein.backend.service.UsuarioService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public PerfilResponse consultarPerfil(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return usuarioService.consultarPerfil(jwt.getSubject());
    }

    @PutMapping("/me")
    public PerfilResponse atualizarPerfil(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AtualizarPerfilRequest request) {
        return usuarioService.atualizarPerfil(jwt.getSubject(), request);
    }

    @PatchMapping("/me/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AlterarSenhaRequest request) {
        usuarioService.alterarSenha(jwt.getSubject(), request);
    }
}
