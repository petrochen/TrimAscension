package com.trimascension.ability;

import net.minecraft.server.level.ServerPlayer;

public abstract class TrimAbility {
    public abstract void activate(ServerPlayer player);
    public abstract int getCooldownTicks();
    public abstract String getTrimId();
    public abstract String getDisplayName();
}
