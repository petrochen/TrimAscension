package com.trimascension.item;

import com.trimascension.TrimAscension;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ModItems {

    // --- Trim Map Items ---
    public static final TrimMapItem EYE_TRIM_MAP      = registerTrimMap("eye_trim_map", "eye");
    public static final TrimMapItem SENTRY_TRIM_MAP   = registerTrimMap("sentry_trim_map", "sentry");
    // v1.1 TIDE, VEX, SNOUT, RIB, SPIRE, DUNE, COAST, WARD, WILD
    public static final TrimMapItem SILENCE_TRIM_MAP  = registerTrimMap("silence_trim_map", "silence");
    public static final TrimMapItem HOST_TRIM_MAP     = registerTrimMap("host_trim_map", "host");
    // v1.1 WAYFINDER, SHAPER, RAISER
    public static final TrimMapItem BOLT_TRIM_MAP     = registerTrimMap("bolt_trim_map", "bolt");
    public static final TrimMapItem FLOW_TRIM_MAP     = registerTrimMap("flow_trim_map", "flow");

    // --- Creative Tab ---
    public static final ResourceKey<CreativeModeTab> TRIM_ASCENSION_GROUP_KEY =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, TrimAscension.id("trim_ascension_items"));

    public static final CreativeModeTab TRIM_ASCENSION_GROUP = Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        TRIM_ASCENSION_GROUP_KEY,
        FabricCreativeModeTab.builder()
            .title(Component.literal("Trim Ascension"))
            .icon(() -> new ItemStack(EYE_TRIM_MAP))
            .displayItems((params, output) -> {
                output.accept(EYE_TRIM_MAP);
                output.accept(SENTRY_TRIM_MAP);
                // v1.1 output.accept(TIDE_TRIM_MAP);
                // v1.1 output.accept(VEX_TRIM_MAP);
                // v1.1 output.accept(SNOUT_TRIM_MAP);
                // v1.1 output.accept(RIB_TRIM_MAP);
                // v1.1 output.accept(SPIRE_TRIM_MAP);
                // v1.1 output.accept(DUNE_TRIM_MAP);
                // v1.1 output.accept(COAST_TRIM_MAP);
                // v1.1 output.accept(WARD_TRIM_MAP);
                // v1.1 output.accept(WILD_TRIM_MAP);
                output.accept(SILENCE_TRIM_MAP);
                output.accept(HOST_TRIM_MAP);
                // v1.1 output.accept(WAYFINDER_TRIM_MAP);
                // v1.1 output.accept(SHAPER_TRIM_MAP);
                // v1.1 output.accept(RAISER_TRIM_MAP);
                output.accept(BOLT_TRIM_MAP);
                output.accept(FLOW_TRIM_MAP);
            })
            .build()
    );

    // --- Helpers ---
    private static TrimMapItem registerTrimMap(String name, String trimId) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, TrimAscension.id(name));
        TrimMapItem item = new TrimMapItem(trimId, new Item.Properties().setId(key));
        Registry.register(BuiltInRegistries.ITEM, key, item);
        return item;
    }

    public static void init() {
        TrimAscension.LOGGER.info("Trim Ascension: ModItems registered.");
    }
}
