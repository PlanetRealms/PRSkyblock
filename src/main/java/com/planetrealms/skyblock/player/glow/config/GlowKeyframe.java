package com.planetrealms.skyblock.player.glow.config;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;

/**
 * A color change at an exact tick within a glow animation.
 */
public record GlowKeyframe(int tick, @NotNull ChatColor color) {

    public GlowKeyframe {
        if (tick < 0)
            throw new IllegalArgumentException("Glow keyframe tick cannot be negative");
        if (color == null || !color.isColor())
            throw new IllegalArgumentException("Glow keyframe must use a Minecraft color");
    }
}
