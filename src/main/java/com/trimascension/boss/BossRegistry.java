package com.trimascension.boss;

import com.trimascension.boss.impl.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class BossRegistry {

    private static final Map<String, TrimBoss> bosses = new HashMap<>();

    public static void init() {
        register(new EyeBoss());
        register(new SentryBoss());
        // v1.1 register(new TideBoss());
        // v1.1 register(new VexBoss());
        // v1.1 register(new SnoutBoss());
        // v1.1 register(new RibBoss());
        // v1.1 register(new SpireBoss());
        // v1.1 register(new DuneBoss());
        // v1.1 register(new CoastBoss());
        // v1.1 register(new WardBoss());
        // v1.1 register(new WildBoss());
        register(new SilenceBoss());
        register(new HostBoss());
        // v1.1 register(new WayfinderBoss());
        // v1.1 register(new ShaperBoss());
        // v1.1 register(new RaiserBoss());
        register(new BoltBoss());
        register(new FlowBoss());

        BossDeathHandler.init();
    }

    private static void register(TrimBoss boss) {
        bosses.put(boss.getTrimId(), boss);
    }

    public static TrimBoss getBoss(String trimId) {
        return bosses.get(trimId);
    }

    public static Collection<TrimBoss> getAll() {
        return bosses.values();
    }
}
