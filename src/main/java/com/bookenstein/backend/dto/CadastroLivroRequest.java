package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CadastroLivroRequest(
        @NotBlank String titulo,
        @NotBlank String autor,
        @NotNull FormatoLivro formato,
        @NotNull PosseLivro posse,
        @NotNull StatusLeitura statusLeitura,
        Boolean favorito
) {}
