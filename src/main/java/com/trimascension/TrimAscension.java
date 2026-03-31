package com.trimascension;

import com.trimascension.ability.AbilityRegistry;
import com.trimascension.boss.BossRegistry;
import com.trimascension.combo.ComboRegistry;
import com.trimascension.command.BossCommand;
import com.trimascension.config.ModConfig;
import com.trimascension.core.CooldownManager;
import com.trimascension.core.EffectManager;
import com.trimascension.event.AbilityActivationHandler;
import com.trimascension.event.TickHandler;
import com.trimascension.item.ModItems;
import com.trimascension.passive.PassiveRegistry;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TrimAscension implements ModInitializer {
    public static final String MOD_ID = "trim_ascension";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModConfig.init();
        ModItems.init();
        CooldownManager.init();
        PassiveRegistry.init();
        AbilityRegistry.init();
        ComboRegistry.init();
        AbilityActivationHandler.init();
        TickHandler.init();
        BossRegistry.init();
        BossCommand.init();
        LOGGER.info("Trim Ascension loaded!");
    }
}
