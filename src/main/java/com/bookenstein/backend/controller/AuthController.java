
package com.bookenstein.backend.controller;

import com.bookenstein.backend.dto.CadastroRequest;
import com.bookenstein.backend.dto.CadastroResponse;
import com.bookenstein.backend.model.Usuario;
import com.bookenstein.backend.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/cadastro")
    public ResponseEntity<CadastroResponse> cadastrar(
            @Valid @RequestBody CadastroRequest request) {

        Usuario usuario = authService.cadastrar(
                request.nome(),
                request.email(),
                request.senha()
        );

        CadastroResponse resposta = new CadastroResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }
}
