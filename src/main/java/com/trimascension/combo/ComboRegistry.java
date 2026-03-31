package com.trimascension.combo;

// v1.1 import com.trimascension.combo.impl.ImmortalWardenCombo;
import com.trimascension.combo.impl.InfernalBerserkerCombo;
// v1.1 import com.trimascension.combo.impl.NatureGuardianCombo;
import com.trimascension.combo.impl.SilentAssassinCombo;
// v1.1 import com.trimascension.combo.impl.StormbringerCombo;

import java.util.ArrayList;
import java.util.List;

public class ComboRegistry {
    private static final List<ComboClass> combos = new ArrayList<>();

    public static void init() {
        register(new SilentAssassinCombo());
        SilentAssassinCombo.registerListeners();
        // v1.1 register(new ImmortalWardenCombo());
        // v1.1 register(new StormbringerCombo());
        // v1.1 register(new NatureGuardianCombo());
        register(new InfernalBerserkerCombo());
    }

    public static void register(ComboClass combo) {
        combos.add(combo);
    }

    public static List<ComboClass> getAll() {
        return combos;
    }

    public static ComboClass findCombo(String color, String trim) {
        for (ComboClass combo : combos) {
            if (combo.getRequiredColor().equals(color) && combo.getRequiredTrim().equals(trim)) {
                return combo;
            }
        }
        return null;
    }
}
