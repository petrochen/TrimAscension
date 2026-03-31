package com.trimascension.boss;

import com.trimascension.TrimAscension;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;

import java.util.Set;

public class BossDeathHandler {

    public static void init() {
        ServerLivingEntityEvents.AFTER_DEATH.register(BossDeathHandler::onEntityDeath);
    }

    private static void onEntityDeath(LivingEntity entity, DamageSource damageSource) {
        if (!(entity.level() instanceof ServerLevel world)) return;

        Set<String> tags = entity.entityTags();
        String foundTrimId = null;

        for (String tag : tags) {
            if (tag.startsWith("trim_boss_")) {
                foundTrimId = tag.substring("trim_boss_".length());
                break;
            }
        }

        if (foundTrimId == null) return;

        TrimBoss boss = BossRegistry.getBoss(foundTrimId);
        if (boss == null) {
            TrimAscension.LOGGER.warn("Boss entity died with tag '{}' but no TrimBoss found for trimId '{}'",
                    "trim_boss_" + foundTrimId, foundTrimId);
            return;
        }

        // Find the killer — prefer the direct attacker if it's a player, else find nearest
        ServerPlayer killer = null;

        if (damageSource.getEntity() instanceof ServerPlayer attackingPlayer) {
            killer = attackingPlayer;
        } else {
            // Find the nearest online player to the entity's position
            double closestDist = Double.MAX_VALUE;
            for (ServerPlayer player : world.players()) {
                double dist = player.distanceToSqr(entity);
                if (dist < closestDist) {
                    closestDist = dist;
                    killer = player;
                }
            }
        }

        boss.onBossDefeated(world, killer);
    }
}
