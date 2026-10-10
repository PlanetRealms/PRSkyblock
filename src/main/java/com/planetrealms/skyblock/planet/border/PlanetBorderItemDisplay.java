package com.planetrealms.skyblock.planet.border;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

/**
 * Immutable display information for a planet border item.
 *
 * @param y      Y coordinate where the item display is spawned at
 * @param height Height of the item display. Transformation is applied to the item display based on this height.
 * @param item   Item that will be displayed as the planet border. This is expected to be a custom item that will make up the border texture.
 */
public record PlanetBorderItemDisplay(int y, int height, @NotNull ConfigItemBuilder item) {
}
