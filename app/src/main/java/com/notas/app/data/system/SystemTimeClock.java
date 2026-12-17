package com.notas.app.data.system;

import com.notas.app.domain.common.Clock;

public final class SystemTimeClock implements Clock {

    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
