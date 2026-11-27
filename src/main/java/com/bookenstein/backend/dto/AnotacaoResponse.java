package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.TipoAnotacao;

import java.time.Instant;

public record AnotacaoResponse(
        String id,
        String livroId,
        TipoAnotacao tipo,
        String conteudo,
        Integer pagina,
        Instant criadoEm,
        Instant atualizadoEm
) {}
