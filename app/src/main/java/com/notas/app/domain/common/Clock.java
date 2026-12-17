package com.notas.app.domain.common;

/** Abstração do relógio do sistema (facilita testes — Inversão de Dependência). */
public interface Clock {
    long now();
}
