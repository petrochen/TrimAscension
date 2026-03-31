package com.trimascension.combo.impl;

import com.trimascension.combo.ComboClass;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.List;

public class NatureGuardianCombo extends ComboClass {

    private static final double AURA_RADIUS = 8.0;

    @Override
    public String getRequiredColor() {
        return "emerald";
    }

    @Override
    public String getRequiredTrim() {
        return "wild";
    }

    @Override
    public String getComboName() {
        return "Nature Guardian";
    }

    @Override
    public void applyComboEffects(ServerPlayer player) {
        ServerLevel world = (ServerLevel) player.level();
        ResourceKey<Level> dimension = world.dimension();

        boolean isHostileDimension = dimension == Level.NETHER || dimension == Level.END;

        if (isHostileDimension) {
            // Drawback: no regen, apply Weakness I instead
            player.removeEffect(MobEffects.REGENERATION);
            player.removeEffect(MobEffects.SATURATION);
            player.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    40, 0,   // Weakness I
                    false, false
            ));
        } else {
            // Overworld / other dimensions: full Nature Guardian benefits
            player.removeEffect(MobEffects.WEAKNESS);

            // Saturation to prevent hunger drain
            player.addEffect(new MobEffectInstance(
                    MobEffects.SATURATION,
                    40, 0,
                    false, false
            ));

            // Regeneration II aura for all players (including self) within 8 blocks
            List<ServerPlayer> nearby = world.getPlayers(
                    otherPlayer -> otherPlayer.distanceToSqr(player) <= AURA_RADIUS * AURA_RADIUS
            );
            for (ServerPlayer target : nearby) {
                target.addEffect(new MobEffectInstance(
                        MobEffects.REGENERATION,
                        40, 1,   // Regeneration II
                        false, false
                ));
            }
        }
    }

    @Override
    public void onRemove(ServerPlayer player) {
        player.removeEffect(MobEffects.REGENERATION);
        player.removeEffect(MobEffects.SATURATION);
        player.removeEffect(MobEffects.WEAKNESS);
    }
}
