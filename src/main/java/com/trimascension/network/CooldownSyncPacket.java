package com.trimascension.network;

import com.trimascension.TrimAscension;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record CooldownSyncPacket(String trimId, int cooldownTicks, String abilityName) implements CustomPacketPayload {
    public static final Identifier COOLDOWN_SYNC_ID = TrimAscension.id("cooldown_sync");
    public static final CustomPacketPayload.Type<CooldownSyncPacket> ID = new CustomPacketPayload.Type<>(COOLDOWN_SYNC_ID);

    public static final StreamCodec<FriendlyByteBuf, CooldownSyncPacket> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, CooldownSyncPacket::trimId,
        ByteBufCodecs.INT, CooldownSyncPacket::cooldownTicks,
        ByteBufCodecs.STRING_UTF8, CooldownSyncPacket::abilityName,
        CooldownSyncPacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
