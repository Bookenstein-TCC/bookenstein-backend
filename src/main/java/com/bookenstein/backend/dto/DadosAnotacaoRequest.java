package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.TipoAnotacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record DadosAnotacaoRequest(
        @NotNull TipoAnotacao tipo,
        @NotBlank @Size(max = 10000) String conteudo,
        @Positive Integer pagina
) {}
