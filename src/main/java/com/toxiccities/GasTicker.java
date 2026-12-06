package com.toxiccities;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import org.joml.Vector3f;

/**
 * Every second: work out the gas level where each player stands.
 * Every 'checkSeconds': drain their mask filters, and if they are not (fully) protected, hurt them.
 */
public final class GasTicker {
    private static final DustParticleOptions GAS_DUST =
            new DustParticleOptions(new Vector3f(0.45f, 0.75f, 0.15f), 1.6f);

    private GasTicker() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        int gas = GasZones.levelAt(level, BlockPos.containing(player.getEyePosition()));
        if (gas == GasZones.NONE) {
            return;
        }

        if (ToxicConfig.PARTICLES.get() && gas >= GasZones.DENSE) {
            int count = gas == GasZones.TOXIC ? 14 : 6;
            level.sendParticles(GAS_DUST, player.getX(), player.getY() + 1.0, player.getZ(),
                    count, 1.5, 0.8, 1.5, 0.0);
        }

        int intervalTicks = ToxicConfig.CHECK_SECONDS.get() * 20;
        if (player.tickCount % intervalTicks != 0) {
            return;
        }

        int units = GasZones.drainFor(gas);
        int unprotected = FieldframeBridge.protect(player, units);

        if (unprotected > 0) {
            double fraction = Math.min(1.0, unprotected / (double) units);
            hurt(player, gas, fraction, intervalTicks);
            player.displayClientMessage(
                    Component.translatable("message.toxiccities.unprotected",
                            Component.translatable("level.toxiccities." + gas))
                            .withStyle(ChatFormatting.RED),
                    true);
        } else {
            int left = FieldframeBridge.remaining(player);
            if (left >= 0 && left <= 30) {
                player.displayClientMessage(
                        Component.translatable("message.toxiccities.filter_low").withStyle(ChatFormatting.YELLOW),
                        true);
            }
        }
    }

    private static void hurt(ServerPlayer player, int gas, double fraction, int intervalTicks) {
        int duration = intervalTicks + 60;

        if (ToxicConfig.APPLY_EFFECTS.get()) {
            switch (gas) {
                case GasZones.THIN -> {
                    effect(player, MobEffects.WEAKNESS, duration, 0);
                }
                case GasZones.DENSE -> {
                    effect(player, MobEffects.WEAKNESS, duration, 0);
                    effect(player, MobEffects.CONFUSION, duration, 0);
                    effect(player, MobEffects.HUNGER, duration, 0);
                }
                case GasZones.TOXIC -> {
                    effect(player, MobEffects.WEAKNESS, duration, 1);
                    effect(player, MobEffects.CONFUSION, duration, 0);
                    effect(player, MobEffects.HUNGER, duration, 1);
                    effect(player, MobEffects.POISON, duration, 0);
                    effect(player, MobEffects.BLINDNESS, 60, 0);
                }
                default -> { }
            }
        }

        double damage = GasZones.damageFor(gas) * fraction;
        if (damage > 0.0) {
            player.hurt(player.level().damageSources().magic(), (float) damage);
        }
    }

    private static void effect(ServerPlayer player, net.minecraft.world.effect.MobEffect effect, int duration, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false, true));
    }
}
