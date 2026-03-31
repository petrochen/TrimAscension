package com.trimascension.combo;

import net.minecraft.server.level.ServerPlayer;

public abstract class ComboClass {
    public abstract String getRequiredColor();
    public abstract String getRequiredTrim();
    public abstract void applyComboEffects(ServerPlayer player);
    public abstract void onRemove(ServerPlayer player);
    public abstract String getComboName();
}
