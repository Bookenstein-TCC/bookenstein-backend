package com.bookenstein.backend.dto;

import com.bookenstein.backend.model.FormatoLivro;
import com.bookenstein.backend.model.PosseLivro;
import com.bookenstein.backend.model.StatusLeitura;

public record FiltrosLivros(
        StatusLeitura statusLeitura,
        FormatoLivro formato,
        PosseLivro posse,
        Boolean favorito,
        String genero
) {
    public boolean temFiltros() {
        return statusLeitura != null || formato != null || posse != null
                || favorito != null || (genero != null && !genero.isBlank());
    }
}
