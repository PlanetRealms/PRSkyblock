package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfig;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;

@UtilityClass
@NotNullByDefault
public class PlanetSettingsLayout {

    /**
     * Reserves configured slots first and fills the remaining open cells in priority order.
     * The slot lookup returns {@code -1} when there are no more open cells.
     */
    public static <T> Map<T, Integer> resolveSlots(
            Map<T, PlanetSettingsConfig> sortedSettings,
            int inventorySize,
            IntUnaryOperator slotFromLogicalIndex
    ) {
        final Map<T, Integer> slots = new LinkedHashMap<>();
        final Set<Integer> reservedSlots = new HashSet<>();

        sortedSettings.forEach((setting, config) -> {
            final Integer slot = config.slot();
            if (slot != null && slot >= 0 && slot < inventorySize && reservedSlots.add(slot))
                slots.put(setting, slot);
        });

        int logicalIndex = 0;
        for (final T setting : sortedSettings.keySet()) {
            if (slots.containsKey(setting))
                continue;

            int slot;
            do {
                slot = slotFromLogicalIndex.applyAsInt(logicalIndex++);
            } while (reservedSlots.contains(slot));
            if (slot == -1)
                break;

            slots.put(setting, slot);
        }

        return slots;
    }
}
