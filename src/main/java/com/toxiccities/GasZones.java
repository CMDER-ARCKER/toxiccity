package com.toxiccities;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;

public final class GasZones {
    public static final int NONE = 0;
    public static final int THIN = 1;
    public static final int DENSE = 2;
    public static final int TOXIC = 3;

    /** Gas level at a position: 0 clear, 1 thin, 2 dense, 3 toxic. */
    public static int levelAt(ServerLevel level, BlockPos pos) {
        String dim = level.dimension().location().toString();
        if (!ToxicConfig.DIMENSIONS.get().contains(dim)) {
            return NONE;
        }

        int depth = ToxicConfig.STREET_LEVEL.get() - pos.getY();
        if (depth >= ToxicConfig.TOXIC_DEPTH.get()) {
            return TOXIC;
        }

        boolean enclosed = level.getBrightness(LightLayer.SKY, pos) <= ToxicConfig.ENCLOSED_SKY_LIGHT.get();
        if (depth >= ToxicConfig.DENSE_DEPTH.get() || enclosed) {
            return DENSE;
        }

        return ToxicConfig.OPEN_AIR_GAS.get() ? THIN : NONE;
    }

    public static int drainFor(int level) {
        return switch (level) {
            case THIN -> ToxicConfig.DRAIN_THIN.get();
            case DENSE -> ToxicConfig.DRAIN_DENSE.get();
            case TOXIC -> ToxicConfig.DRAIN_TOXIC.get();
            default -> 0;
        };
    }

    public static double damageFor(int level) {
        return switch (level) {
            case THIN -> ToxicConfig.DAMAGE_THIN.get();
            case DENSE -> ToxicConfig.DAMAGE_DENSE.get();
            case TOXIC -> ToxicConfig.DAMAGE_TOXIC.get();
            default -> 0.0;
        };
    }

    private GasZones() {}
}
