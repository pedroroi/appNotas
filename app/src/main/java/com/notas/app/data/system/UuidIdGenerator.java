package com.notas.app.data.system;

import com.notas.app.domain.common.IdGenerator;

import java.util.UUID;

public final class UuidIdGenerator implements IdGenerator {

    @Override
    public String newId() {
        return UUID.randomUUID().toString();
    }
}
