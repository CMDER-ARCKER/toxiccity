package com.toxiccities;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * Config file: config/toxiccities-common.toml (created the first time you start the game).
 */
public final class ToxicConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> DIMENSIONS;
    public static final ForgeConfigSpec.IntValue STREET_LEVEL;
    public static final ForgeConfigSpec.IntValue DENSE_DEPTH;
    public static final ForgeConfigSpec.IntValue TOXIC_DEPTH;
    public static final ForgeConfigSpec.IntValue ENCLOSED_SKY_LIGHT;
    public static final ForgeConfigSpec.BooleanValue OPEN_AIR_GAS;

    public static final ForgeConfigSpec.IntValue CHECK_SECONDS;
    public static final ForgeConfigSpec.IntValue DRAIN_THIN;
    public static final ForgeConfigSpec.IntValue DRAIN_DENSE;
    public static final ForgeConfigSpec.IntValue DRAIN_TOXIC;

    public static final ForgeConfigSpec.BooleanValue APPLY_EFFECTS;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_THIN;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_DENSE;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_TOXIC;
    public static final ForgeConfigSpec.BooleanValue PARTICLES;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Where the gas is").push("zones");
        DIMENSIONS = b.comment("Dimensions that have toxic gas. Add \"minecraft:overworld\" if Lost Cities also generates cities there.")
                .defineListAllowEmpty("dimensions", List.of("lostcities:lostcity"), o -> o instanceof String);
        STREET_LEVEL = b.comment("Y level of the city streets. Lost Cities default is 71.")
                .defineInRange("streetLevel", 71, -64, 320);
        DENSE_DEPTH = b.comment("Blocks below street level where the gas becomes DENSE (cellars).")
                .defineInRange("denseDepth", 3, 0, 400);
        TOXIC_DEPTH = b.comment("Blocks below street level where the gas becomes TOXIC (deep cellars, subways).")
                .defineInRange("toxicDepth", 12, 0, 400);
        ENCLOSED_SKY_LIGHT = b.comment("Sky light at or below this value counts as 'indoors' and makes the gas DENSE.")
                .defineInRange("enclosedSkyLight", 7, 0, 15);
        OPEN_AIR_GAS = b.comment("If false, open streets and rooftops have no gas. Only indoors and underground do.")
                .define("openAirGas", true);
        b.pop();

        b.comment("How fast gas mask filters drain (Fieldframe filters hold 150 units each, 2 per mask)").push("filters");
        CHECK_SECONDS = b.comment("Seconds between gas checks. Drain and damage values below apply once per check.")
                .defineInRange("checkSeconds", 5, 1, 60);
        DRAIN_THIN = b.comment("Filter units drained per check in THIN gas (open air).")
                .defineInRange("drainThin", 1, 1, 1000);
        DRAIN_DENSE = b.comment("Filter units drained per check in DENSE gas (indoors).")
                .defineInRange("drainDense", 4, 1, 1000);
        DRAIN_TOXIC = b.comment("Filter units drained per check in TOXIC gas (deep underground).")
                .defineInRange("drainToxic", 10, 1, 1000);
        b.pop();

        b.comment("What happens when you are not protected (no mask, or filters empty)").push("harm");
        APPLY_EFFECTS = b.comment("Apply potion effects (weakness, nausea, hunger, poison, blindness).")
                .define("applyEffects", true);
        DAMAGE_THIN = b.comment("Damage per check in THIN gas, in half hearts.")
                .defineInRange("damageThin", 0.0, 0.0, 100.0);
        DAMAGE_DENSE = b.comment("Damage per check in DENSE gas, in half hearts.")
                .defineInRange("damageDense", 1.0, 0.0, 100.0);
        DAMAGE_TOXIC = b.comment("Damage per check in TOXIC gas, in half hearts.")
                .defineInRange("damageToxic", 2.0, 0.0, 100.0);
        b.pop();

        b.comment("Visuals").push("visual");
        PARTICLES = b.comment("Show green gas particles around players in DENSE and TOXIC gas.")
                .define("particles", true);
        b.pop();

        SPEC = b.build();
    }

    private ToxicConfig() {}
}
