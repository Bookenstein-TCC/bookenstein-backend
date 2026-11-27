package com.bookenstein.backend.controller;

import com.bookenstein.backend.dto.AnotacaoResponse;
import com.bookenstein.backend.dto.DadosAnotacaoRequest;
import com.bookenstein.backend.service.AnotacaoService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/livros/{livroId}/anotacoes")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class AnotacaoController {

    private final AnotacaoService anotacaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnotacaoResponse cadastrar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String livroId, @Valid @RequestBody DadosAnotacaoRequest request) {
        return anotacaoService.cadastrar(jwt.getSubject(), livroId, request);
    }

    @GetMapping
    public List<AnotacaoResponse> listar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt, @PathVariable String livroId) {
        return anotacaoService.listar(jwt.getSubject(), livroId);
    }

    @GetMapping("/{anotacaoId}")
    public AnotacaoResponse consultar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String livroId, @PathVariable String anotacaoId) {
        return anotacaoService.consultar(jwt.getSubject(), livroId, anotacaoId);
    }

    @PutMapping("/{anotacaoId}")
    public AnotacaoResponse atualizar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String livroId, @PathVariable String anotacaoId,
            @Valid @RequestBody DadosAnotacaoRequest request) {
        return anotacaoService.atualizar(jwt.getSubject(), livroId, anotacaoId, request);
    }

    @DeleteMapping("/{anotacaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String livroId, @PathVariable String anotacaoId) {
        anotacaoService.excluir(jwt.getSubject(), livroId, anotacaoId);
    }
}
