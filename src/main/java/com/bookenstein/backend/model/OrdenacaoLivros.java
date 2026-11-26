package com.bookenstein.backend.model;

import org.springframework.data.domain.Sort;

public enum OrdenacaoLivros {
    ID(Sort.by("id")),
    TITULO(Sort.by("titulo", "id")),
    AUTOR(Sort.by("autor", "id")),
    RECENTES(Sort.by(Sort.Direction.DESC, "criadoEm", "id"));

    private final Sort sort;

    OrdenacaoLivros(Sort sort) {
        this.sort = sort;
    }

    public Sort sort() {
        return sort;
    }
}
