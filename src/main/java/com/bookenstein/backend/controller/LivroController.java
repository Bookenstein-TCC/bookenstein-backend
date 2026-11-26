package com.bookenstein.backend.controller;

import com.bookenstein.backend.dto.DadosLivroRequest;
import com.bookenstein.backend.dto.FiltrosLivros;
import com.bookenstein.backend.dto.ProgressoLivroRequest;
import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.OrdenacaoLivros;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;
import com.bookenstein.backend.dto.LivroResponse;
import com.bookenstein.backend.dto.PaginaLivrosResponse;
import com.bookenstein.backend.service.LivroService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/livros")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class LivroController {

    private final LivroService livroService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LivroResponse cadastrar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody DadosLivroRequest request) {
        return livroService.cadastrar(jwt.getSubject(), request);
    }

    @GetMapping
    public PaginaLivrosResponse listar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int tamanho,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) StatusLeitura statusLeitura,
            @RequestParam(required = false) FormatoLivro formato,
            @RequestParam(required = false) PosseLivro posse,
            @RequestParam(required = false) Boolean favorito,
            @RequestParam(required = false) String genero,
            @RequestParam(defaultValue = "ID") OrdenacaoLivros ordenacao) {
        FiltrosLivros filtros = new FiltrosLivros(statusLeitura, formato, posse, favorito, genero);
        return livroService.listar(jwt.getSubject(), pagina, tamanho, busca, filtros, ordenacao);
    }

    @GetMapping("/{id}")
    public LivroResponse consultar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id) {
        return livroService.consultar(jwt.getSubject(), id);
    }

    @PutMapping("/{id}")
    public LivroResponse atualizar(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id,
            @Valid @RequestBody DadosLivroRequest request) {
        return livroService.atualizar(jwt.getSubject(), id, request);
    }

    @PatchMapping("/{id}/progresso")
    public LivroResponse atualizarProgresso(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id,
            @Valid @RequestBody ProgressoLivroRequest request) {
        return livroService.atualizarProgresso(jwt.getSubject(), id, request.paginaAtual());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt,
            @PathVariable String id) {
        livroService.excluir(jwt.getSubject(), id);
    }
}
