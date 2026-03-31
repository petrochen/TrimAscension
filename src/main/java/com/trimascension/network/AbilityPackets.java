package com.trimascension.network;

import com.trimascension.TrimAscension;
import com.trimascension.ability.AbilityRegistry;
import com.trimascension.ability.TrimAbility;
import com.trimascension.core.ArmorSetDetector;
import com.trimascension.core.CooldownManager;
import com.trimascension.core.DrawbackManager;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public class AbilityPackets {
    public static final Identifier ACTIVATE_ID = TrimAscension.id("activate_ability");

    public record ActivateAbilityPayload() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<ActivateAbilityPayload> ID = new CustomPacketPayload.Type<>(ACTIVATE_ID);
        public static final StreamCodec<FriendlyByteBuf, ActivateAbilityPayload> CODEC =
            StreamCodec.unit(new ActivateAbilityPayload());

        @Override
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
            return ID;
        }
    }

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(ActivateAbilityPayload.ID, ActivateAbilityPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CooldownSyncPacket.ID, CooldownSyncPacket.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ActivateAbilityPayload.ID, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                Optional<String> trim = ArmorSetDetector.detectFullTrimSet(player);
                if (trim.isEmpty()) return;

                TrimAbility ability = AbilityRegistry.getAbility(trim.get());
                if (ability == null) return;

                if (CooldownManager.isOnCooldown(player, ability.getTrimId())) {
                    long remainingMs = CooldownManager.getRemainingCooldownMs(player, ability.getTrimId());
                    long remainingSec = (remainingMs + 999L) / 1000L;
                    player.connection.send(new ClientboundSetActionBarTextPacket(
                        Component.literal(ability.getDisplayName() + " on cooldown: " + remainingSec + "s")
                    ));
                    return;
                }

                ability.activate(player);
                DrawbackManager.recordUse(player);
                CooldownManager.setCooldown(player, ability.getTrimId(), ability.getCooldownTicks());
                ServerPlayNetworking.send(player, new CooldownSyncPacket(
                    ability.getTrimId(),
                    ability.getCooldownTicks(),
                    ability.getDisplayName()
                ));
            });
        });
    }

    public static void sendActivateAbility() {
        ClientPlayNetworking.send(new ActivateAbilityPayload());
    }
}
