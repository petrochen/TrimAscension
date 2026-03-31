package com.trimascension.item;

import com.trimascension.config.ModConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;

import java.util.Random;

public class TrimMapItem extends Item {

    private static final Random RANDOM = new Random();
    private static final int BASE_COOLDOWN_TICKS = 20 * 60; // 60 seconds

    private final String trimId;

    public TrimMapItem(String trimId, Item.Properties properties) {
        super(properties.stacksTo(1));
        this.trimId = trimId;
    }

    public String getTrimId() {
        return trimId;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);

        if (world.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerPlayer player = (ServerPlayer) user;

        // Apply cooldown
        int cooldownTicks = getCooldownTicks();
        player.getCooldowns().addCooldown(stack, cooldownTicks);

        // Generate random coordinates 5000-15000 blocks from spawn
        int sign1 = RANDOM.nextBoolean() ? 1 : -1;
        int sign2 = RANDOM.nextBoolean() ? 1 : -1;
        int x = sign1 * (5000 + RANDOM.nextInt(10001));
        int z = sign2 * (5000 + RANDOM.nextInt(10001));

        // Send message to player with coordinates
        player.sendSystemMessage(
            Component.literal("[Trim Ascension] " + formatTrimName(trimId)
                + " structure located near coordinates: X=" + x + ", Z=" + z)
        );

        // Give the player a filled map with custom name
        ItemStack mapStack = new ItemStack(Items.MAP);
        player.getInventory().add(mapStack);

        return InteractionResult.SUCCESS;
    }

    private int getCooldownTicks() {
        double multiplier = ModConfig.COOLDOWN_MULTIPLIER;
        // Check trim-specific override
        if (ModConfig.TRIM_COOLDOWN_OVERRIDES.containsKey(trimId)) {
            multiplier = ModConfig.TRIM_COOLDOWN_OVERRIDES.get(trimId);
        }
        return (int) (BASE_COOLDOWN_TICKS * multiplier);
    }

    private static String formatTrimName(String trimId) {
        if (trimId == null || trimId.isEmpty()) return trimId;
        return Character.toUpperCase(trimId.charAt(0)) + trimId.substring(1);
    }
}
