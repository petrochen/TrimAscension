package com.trimascension.passive;

import net.minecraft.server.level.ServerPlayer;

public abstract class PassiveAbility {
    public abstract void applyTick(ServerPlayer player);
    public abstract void onRemove(ServerPlayer player);
    public abstract String getColorId();
    public abstract String getDisplayName();
}
