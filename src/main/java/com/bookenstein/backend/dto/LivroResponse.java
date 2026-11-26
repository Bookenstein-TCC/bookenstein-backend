package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record LivroResponse(
        String id,
        String proprietarioId,
        String titulo,
        String autor,
        FormatoLivro formato,
        PosseLivro posse,
        StatusLeitura statusLeitura,
        boolean favorito,
        String editora,
        String idioma,
        String isbn,
        String descricao,
        List<String> generos,
        Integer totalPaginas,
        LocalDate inicioLeitura,
        LocalDate conclusaoLeitura,
        Integer nota,
        Integer paginaAtual,
        Double progresso,
        Instant criadoEm,
        Instant atualizadoEm
) {}
