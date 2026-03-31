package com.trimascension.core;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class ArmorSetDetector {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static Optional<String> detectFullTrimSet(ServerPlayer player) {
        String firstPattern = null;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) return Optional.empty();

            ArmorTrim trim = stack.get(DataComponents.TRIM);
            if (trim == null) return Optional.empty();

            String pattern = trim.pattern().value().assetId().getPath();
            if (firstPattern == null) {
                firstPattern = pattern;
            } else if (!firstPattern.equals(pattern)) {
                return Optional.empty();
            }
        }
        return Optional.ofNullable(firstPattern);
    }

    public static Optional<String> detectArmorColor(ServerPlayer player) {
        String firstMaterial = null;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty()) return Optional.empty();

            ArmorTrim trim = stack.get(DataComponents.TRIM);
            if (trim == null) return Optional.empty();

            String material = trim.material().value().assets().base().suffix();
            if (firstMaterial == null) {
                firstMaterial = material;
            } else if (!firstMaterial.equals(material)) {
                return Optional.empty();
            }
        }
        return Optional.ofNullable(firstMaterial);
    }
}
