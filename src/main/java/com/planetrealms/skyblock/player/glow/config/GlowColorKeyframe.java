package com.planetrealms.skyblock.player.glow.config;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNull;

/** A color change within a repeating glow color sequence. */
public record GlowColorKeyframe(int tick, @NotNull ChatColor color) {
    public GlowColorKeyframe {
        if (tick < 0)
            throw new IllegalArgumentException("Glow color keyframe tick cannot be negative");
        if (color == null || !color.isColor())
            throw new IllegalArgumentException("Glow color keyframe must have a Minecraft color");
    }
}
