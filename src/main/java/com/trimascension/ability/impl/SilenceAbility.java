package com.trimascension.ability.impl;

import com.trimascension.ability.TrimAbility;
import com.trimascension.util.ParticleHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class SilenceAbility extends TrimAbility {

    // Track invisible players and their stored armor
    private static final Map<UUID, ArmorSnapshot> activePhase = new HashMap<>();
    private static boolean tickRegistered = false;

    private record ArmorSnapshot(
        ItemStack head, ItemStack chest, ItemStack legs, ItemStack feet,
        int ticksRemaining
    ) {}

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static void registerTickHandler() {
        if (tickRegistered) return;
        tickRegistered = true;

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Iterator<Map.Entry<UUID, ArmorSnapshot>> it = activePhase.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, ArmorSnapshot> entry = it.next();
                ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
                ArmorSnapshot snap = entry.getValue();

                if (player == null) {
                    it.remove();
                    continue;
                }

                int remaining = snap.ticksRemaining - 1;

                if (remaining <= 0) {
                    // Phase ended — restore armor
                    restoreArmor(player, snap);
                    it.remove();

                    // End sound
                    ServerLevel world = (ServerLevel) player.level();
                    world.playSound(null, player.blockPosition(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7f, 0.8f);
                    continue;
                }

                // Update remaining ticks
                entry.setValue(new ArmorSnapshot(
                    snap.head, snap.chest, snap.legs, snap.feet, remaining
                ));

                // Re-apply invisibility every tick to prevent it from being removed
                // by other systems (like combo tick handler)
                player.addEffect(new MobEffectInstance(
                    MobEffects.INVISIBILITY, 40, 0, false, false
                ));

                // Keep armor slots empty (in case something re-equips)
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    if (!player.getItemBySlot(slot).isEmpty()) {
                        player.setItemSlot(slot, ItemStack.EMPTY);
                    }
                }

                // Subtle particles every 10 ticks
                if (remaining % 10 == 0) {
                    ServerLevel world = (ServerLevel) player.level();
                    world.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        player.getX(), player.getY() + 1.0, player.getZ(),
                        3, 0.2, 0.4, 0.2, 0.01);
                }
            }
        });
    }

    private static void restoreArmor(ServerPlayer player, ArmorSnapshot snap) {
        player.setItemSlot(EquipmentSlot.HEAD, snap.head);
        player.setItemSlot(EquipmentSlot.CHEST, snap.chest);
        player.setItemSlot(EquipmentSlot.LEGS, snap.legs);
        player.setItemSlot(EquipmentSlot.FEET, snap.feet);
    }

    @Override
    public void activate(ServerPlayer player) {
        // Don't activate if already phased
        if (activePhase.containsKey(player.getUUID())) return;

        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null, player.blockPosition(),
            SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Snapshot and remove armor (makes player truly invisible)
        ArmorSnapshot snap = new ArmorSnapshot(
            player.getItemBySlot(EquipmentSlot.HEAD).copy(),
            player.getItemBySlot(EquipmentSlot.CHEST).copy(),
            player.getItemBySlot(EquipmentSlot.LEGS).copy(),
            player.getItemBySlot(EquipmentSlot.FEET).copy(),
            200 // 10 seconds
        );
        activePhase.put(player.getUUID(), snap);

        // Clear armor visually
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            player.setItemSlot(slot, ItemStack.EMPTY);
        }

        // Apply effects
        player.addEffect(new MobEffectInstance(
            MobEffects.INVISIBILITY, 220, 0, false, false)); // slightly longer than 200 ticks buffer
        player.addEffect(new MobEffectInstance(
            MobEffects.SPEED, 220, 0, false, false));

        // Poof particles
        Vec3 pos = player.position();
        ParticleHelper.spawnBurst(world, pos.add(0, 1.0, 0), 30, ParticleTypes.REVERSE_PORTAL);
    }

    @Override
    public int getCooldownTicks() {
        return 300; // 15 seconds
    }

    @Override
    public String getTrimId() {
        return "silence";
    }

    @Override
    public String getDisplayName() {
        return "Invisibility Phase";
    }
}
