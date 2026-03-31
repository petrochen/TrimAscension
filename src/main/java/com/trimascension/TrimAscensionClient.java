package com.trimascension;

import com.trimascension.client.CooldownHudData;
import com.trimascension.client.CooldownHudRenderer;
import com.trimascension.network.AbilityPackets;
import com.trimascension.network.CooldownSyncPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class TrimAscensionClient implements ClientModInitializer {
    public static KeyMapping ABILITY_KEY;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            TrimAscension.id("category.trim_ascension")
        );
        ABILITY_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.trim_ascension.activate_ability",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (ABILITY_KEY.consumeClick()) {
                AbilityPackets.sendActivateAbility();
            }
        });

        // Register S2C cooldown sync receiver
        ClientPlayNetworking.registerGlobalReceiver(CooldownSyncPacket.ID, (payload, context) -> {
            context.client().execute(() ->
                CooldownHudData.setCooldown(payload.abilityName(), payload.cooldownTicks())
            );
        });

        // Register the HUD renderer
        CooldownHudRenderer.init();
    }
}
