package com.planetrealms.skyblock.player.glow.config;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.Nullable;

/**
 * A color change at an exact tick within a glow animation.
 */
public record GlowKeyframe(int tick, @Nullable ChatColor color) { // null switches the glow off

    public GlowKeyframe {
        if (tick < 0)
            throw new IllegalArgumentException("Glow keyframe tick cannot be negative");
        if (color != null && !color.isColor())
            throw new IllegalArgumentException("Glow keyframe must use a Minecraft color");
    }
}
