package com.bookenstein.backend.dto;

public record LoginResponse(
        String token,
        String tipo
) {}
