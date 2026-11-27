package com.bookenstein.backend.model;

import java.time.Instant;

public record Anotacao(
        String anotacaoId,
        TipoAnotacao tipo,
        String conteudo,
        Integer pagina,
        Instant criadoEm,
        Instant atualizadoEm
) {}
