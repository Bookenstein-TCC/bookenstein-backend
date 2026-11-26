package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;

public record LivroResponse(
        String id,
        String proprietarioId,
        String titulo,
        String autor,
        FormatoLivro formato,
        PosseLivro posse,
        StatusLeitura statusLeitura,
        boolean favorito
) {}
