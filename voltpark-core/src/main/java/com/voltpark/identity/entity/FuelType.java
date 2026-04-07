package com.voltpark.identity.entity;

import lombok.Getter;

@Getter
public enum FuelType {
    PETROL(false),
    DIESEL(false),
    EV(true),
    HYBRID(true);

    private final boolean requiresCharging;

    FuelType(boolean requiresCharging) {
        this.requiresCharging = requiresCharging;
    }
}
