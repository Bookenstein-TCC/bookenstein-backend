package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public record DadosLivroRequest(
        @NotBlank String titulo,
        @NotBlank String autor,
        @NotNull FormatoLivro formato,
        @NotNull PosseLivro posse,
        @NotNull StatusLeitura statusLeitura,
        Boolean favorito,
        String editora,
        String idioma,
        String isbn,
        String descricao,
        List<String> generos,
        @Positive Integer totalPaginas,
        LocalDate inicioLeitura,
        LocalDate conclusaoLeitura,
        @Positive @Max(5) Integer nota
) {}
