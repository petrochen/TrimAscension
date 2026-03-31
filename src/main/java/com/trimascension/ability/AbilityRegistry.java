package com.trimascension.ability;

import com.trimascension.ability.impl.BoltAbility;
// v1.1 import com.trimascension.ability.impl.CoastAbility;
// v1.1 import com.trimascension.ability.impl.DuneAbility;
import com.trimascension.ability.impl.EyeAbility;
import com.trimascension.ability.impl.FlowAbility;
import com.trimascension.ability.impl.HostAbility;
// v1.1 import com.trimascension.ability.impl.RaiserAbility;
// v1.1 import com.trimascension.ability.impl.RibAbility;
import com.trimascension.ability.impl.SentryAbility;
// v1.1 import com.trimascension.ability.impl.ShaperAbility;
import com.trimascension.ability.impl.SilenceAbility;
// v1.1 import com.trimascension.ability.impl.SnoutAbility;
// v1.1 import com.trimascension.ability.impl.SpireAbility;
// v1.1 import com.trimascension.ability.impl.TideAbility;
// v1.1 import com.trimascension.ability.impl.VexAbility;
// v1.1 import com.trimascension.ability.impl.WardAbility;
// v1.1 import com.trimascension.ability.impl.WayfinderAbility;
// v1.1 import com.trimascension.ability.impl.WildAbility;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class AbilityRegistry {
    private static final Map<String, TrimAbility> abilities = new HashMap<>();

    public static void init() {
        register(new EyeAbility());
        register(new SentryAbility());
        // v1.1 register(new TideAbility());
        // v1.1 register(new VexAbility());
        // v1.1 register(new SnoutAbility());
        // v1.1 register(new RibAbility());
        // v1.1 register(new SpireAbility());
        // v1.1 register(new DuneAbility());
        // v1.1 register(new CoastAbility());
        // v1.1 register(new WardAbility());
        // v1.1 register(new WildAbility());
        register(new SilenceAbility());
        register(new HostAbility());
        // v1.1 register(new WayfinderAbility());
        // v1.1 register(new ShaperAbility());
        // v1.1 register(new RaiserAbility());
        register(new BoltAbility());
        register(new FlowAbility());
        // Register FlowAbility's tick handler for the temporal field
        FlowAbility.registerTickHandler();
        EyeAbility.registerTickHandler();
        BoltAbility.registerTickHandler();
        SilenceAbility.registerTickHandler();
    }

    public static void register(TrimAbility ability) {
        abilities.put(ability.getTrimId(), ability);
    }

    public static TrimAbility getAbility(String trimId) {
        return abilities.get(trimId);
    }

    public static Collection<TrimAbility> getAll() {
        return abilities.values();
    }
}
