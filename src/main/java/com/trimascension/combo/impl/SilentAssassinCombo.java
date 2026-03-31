package com.trimascension.combo.impl;

import com.trimascension.combo.ComboClass;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.LightLayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SilentAssassinCombo extends ComboClass {

    private static final Set<UUID> activePlayers = new HashSet<>();
    private static final double BACKSTAB_MULTIPLIER = 2.5;
    private static boolean listenerRegistered = false;

    public static void registerListeners() {
        if (listenerRegistered) return;
        listenerRegistered = true;

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide()) return InteractionResult.PASS;
            if (!activePlayers.contains(player.getUUID())) return InteractionResult.PASS;
            if (!(entity instanceof LivingEntity target)) return InteractionResult.PASS;

            // Check if attacking from behind
            if (isAttackingFromBehind(player, target)) {
                // Apply bonus damage via Strength III briefly (just before the hit lands)
                player.addEffect(new MobEffectInstance(
                    MobEffects.SPEED,
                    5, 3, // Strength IV for a fraction of a second (amplifier 3)
                    false, false
                ));
                player.addEffect(new MobEffectInstance(
                    MobEffects.STRENGTH,
                    5, 3,
                    false, false
                ));

                // Visual feedback
                if (world instanceof ServerLevel serverWorld) {
                    serverWorld.sendParticles(
                        net.minecraft.core.particles.ParticleTypes.CRIT,
                        target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                        20, 0.3, 0.3, 0.3, 0.1
                    );
                }
            }

            return InteractionResult.PASS;
        });
    }

    /**
     * Check if the attacker is behind the target entity.
     * Compare the attacker's position relative to the target's facing direction.
     * If the dot product of (attacker->target direction) and (target's look direction) is positive,
     * the attacker is behind the target.
     */
    private static boolean isAttackingFromBehind(net.minecraft.world.entity.player.Player attacker, LivingEntity target) {
        // Target's look direction (where they're facing)
        Vec3 targetLook = target.getLookAngle();

        // Vector from target to attacker
        Vec3 targetToAttacker = attacker.position().subtract(target.position()).normalize();

        // If dot product is negative, attacker is behind the target
        // (target is looking away from the attacker)
        double dot = targetLook.dot(targetToAttacker);
        return dot < -0.3; // threshold: roughly behind (within ~110 degree cone from back)
    }

    @Override
    public String getRequiredColor() {
        return "amethyst";
    }

    @Override
    public String getRequiredTrim() {
        return "silence";
    }

    @Override
    public String getComboName() {
        return "Silent Assassin";
    }

    @Override
    public void applyComboEffects(ServerPlayer player) {
        activePlayers.add(player.getUUID());

        int blockLight = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition());
        int skyLight = player.level().getBrightness(LightLayer.SKY, player.blockPosition());
        int lightLevel = Math.max(blockLight, skyLight - player.level().getSkyDarken());

        // Speed II — always active
        player.addEffect(new MobEffectInstance(
            MobEffects.SPEED, 40, 1, false, false
        ));

        // Invisibility when light level < 7
        if (lightLevel < 7) {
            player.addEffect(new MobEffectInstance(
                MobEffects.INVISIBILITY, 40, 0, false, false
            ));
        } else {
            player.removeEffect(MobEffects.INVISIBILITY);
        }

        // Drawback: Weakness I in bright daylight (sky light > 11)
        long dayTime = player.level().getOverworldClockTime() % 24000;
        boolean isDay = dayTime < 13000 || dayTime > 23000;
        if (skyLight > 11 && isDay) {
            player.addEffect(new MobEffectInstance(
                MobEffects.WEAKNESS, 40, 0, false, false
            ));
        } else {
            player.removeEffect(MobEffects.WEAKNESS);
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        activePlayers.remove(player.getUUID());
        player.removeEffect(MobEffects.INVISIBILITY);
        player.removeEffect(MobEffects.SPEED);
        player.removeEffect(MobEffects.STRENGTH);
        player.removeEffect(MobEffects.WEAKNESS);
    }
}
