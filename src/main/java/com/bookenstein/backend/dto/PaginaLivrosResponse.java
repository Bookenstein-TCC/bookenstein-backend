package com.bookenstein.backend.dto;

import java.util.List;

public record PaginaLivrosResponse(
        List<LivroResponse> itens,
        int pagina,
        int tamanho,
        long totalItens,
        int totalPaginas
) {}
