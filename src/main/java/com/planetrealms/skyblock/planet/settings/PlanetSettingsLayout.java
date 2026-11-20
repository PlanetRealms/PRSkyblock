package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.IF.pane.util.Mask;
import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfig;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@UtilityClass
@NotNullByDefault
public class PlanetSettingsLayout {

    /**
     * Reserves configured slots first and fills the remaining open cells in priority order.
     */
    public static <T> Map<T, Integer> resolveSlots(Map<T, PlanetSettingsConfig> sortedSettings, Mask mask) {
        final int width = mask.getLength();
        final int size = width * mask.getHeight();
        final Map<T, Integer> slots = new LinkedHashMap<>();
        final Set<Integer> reservedSlots = new HashSet<>();

        sortedSettings.forEach((setting, config) -> {
            final Integer slot = config.slot();
            if (slot != null && slot >= 0 && slot < size && reservedSlots.add(slot))
                slots.put(setting, slot);
        });

        int slot = 0;
        for (final T setting : sortedSettings.keySet()) {
            if (slots.containsKey(setting))
                continue;

            while (slot < size && (!mask.isEnabled(slot % width, slot / width) || reservedSlots.contains(slot)))
                slot++;
            if (slot == size)
                break;

            slots.put(setting, slot++);
        }

        return slots;
    }
}
