package com.trimascension.boss;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BossData extends SavedData {

    private final Set<String> defeatedBosses = new HashSet<>();

    public static final Codec<BossData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.STRING.listOf().fieldOf("defeatedBosses").forGetter(d -> new ArrayList<>(d.defeatedBosses))
        ).apply(instance, list -> {
            BossData data = new BossData();
            data.defeatedBosses.addAll(list);
            return data;
        })
    );

    public static final SavedDataType<BossData> TYPE = new SavedDataType<>(
        Identifier.fromNamespaceAndPath("trim_ascension", "bosses"),
        BossData::new,
        CODEC,
        DataFixTypes.SAVED_DATA_SCOREBOARD
    );

    public BossData() {
    }

    public static BossData get(ServerLevel world) {
        return world.getDataStorage().computeIfAbsent(TYPE);
    }

    public void markDefeated(String trimId) {
        defeatedBosses.add(trimId);
        setDirty();
    }

    public boolean isDefeated(String trimId) {
        return defeatedBosses.contains(trimId);
    }

    public void removeDefeated(String trimId) {
        defeatedBosses.remove(trimId);
        setDirty();
    }

    public void clearAll() {
        defeatedBosses.clear();
        setDirty();
    }
}
