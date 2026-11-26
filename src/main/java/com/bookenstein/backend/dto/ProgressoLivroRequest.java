package com.bookenstein.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ProgressoLivroRequest(@NotNull @PositiveOrZero Integer paginaAtual) {}
