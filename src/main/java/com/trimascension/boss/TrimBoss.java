package com.trimascension.boss;

import com.trimascension.TrimAscension;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

public abstract class TrimBoss {

    protected final String trimId;
    protected final String bossName;
    protected final EntityType<?> entityType;

    protected TrimBoss(String trimId, String bossName, EntityType<?> entityType) {
        this.trimId = trimId;
        this.bossName = bossName;
        this.entityType = entityType;
    }

    public String getTrimId() {
        return trimId;
    }

    public String getBossName() {
        return bossName;
    }

    public EntityType<?> getEntityType() {
        return entityType;
    }

    public abstract void customizeBoss(LivingEntity boss);

    public boolean trySpawnBoss(ServerLevel world, BlockPos pos, ServerPlayer summoner) {
        BossData data = BossData.get(world);
        if (data.isDefeated(trimId)) {
            summoner.sendSystemMessage(Component.literal("§cThis boss has already been defeated!"));
            return false;
        }

        LivingEntity boss = (LivingEntity) entityType.spawn(world, pos, EntitySpawnReason.COMMAND);
        if (boss == null) {
            summoner.sendSystemMessage(Component.literal("§cFailed to spawn boss."));
            return false;
        }

        customizeBoss(boss);

        boss.setCustomName(Component.literal("§6" + bossName));
        boss.setCustomNameVisible(true);
        boss.setGlowingTag(true);

        // Tag the entity so we can track death
        boss.addTag("trim_boss_" + trimId);

        TrimAscension.LOGGER.info("Spawned boss '{}' ({}) at {}", bossName, trimId, pos);
        return true;
    }

    public void onBossDefeated(ServerLevel world, ServerPlayer killer) {
        BossData data = BossData.get(world);
        data.markDefeated(trimId);

        // Drop the smithing template item
        dropTrimTemplate(world, killer);

        // Announce to all players
        Component announcement = Component.literal("§6[Trim Ascension] §e" + bossName + " §ahas been defeated!");
        world.getServer().getPlayerList().broadcastSystemMessage(announcement, false);

        // Spawn celebration particles around killer
        if (killer != null) {
            world.sendParticles(
                ParticleTypes.TOTEM_OF_UNDYING,
                killer.getX(), killer.getY() + 1, killer.getZ(),
                60, 1.0, 1.0, 1.0, 0.3
            );
            world.sendParticles(
                ParticleTypes.FIREWORK,
                killer.getX(), killer.getY() + 1, killer.getZ(),
                30, 1.5, 1.5, 1.5, 0.1
            );
        }

        TrimAscension.LOGGER.info("Boss '{}' defeated by player '{}'", bossName,
                killer != null ? killer.getName().getString() : "unknown");
    }

    private void dropTrimTemplate(ServerLevel world, ServerPlayer near) {
        if (near == null) return;

        // Look up the smithing template from the vanilla registry
        // Template item IDs follow the pattern: minecraft:<trimId>_armor_trim_smithing_template
        Identifier templateId = Identifier.fromNamespaceAndPath("minecraft", trimId + "_armor_trim_smithing_template");
        var optItem = BuiltInRegistries.ITEM.getOptional(templateId);

        if (optItem.isPresent()) {
            ItemStack stack = new ItemStack(optItem.get());
            near.drop(stack, false);
        } else {
            TrimAscension.LOGGER.warn("Could not find trim smithing template item: {}", templateId);
        }
    }
}
