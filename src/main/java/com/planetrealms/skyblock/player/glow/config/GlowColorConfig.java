package com.planetrealms.skyblock.player.glow.config;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * A color can be constant (one keyframe) or change over time, e.g. rainbow.
 * Color keyframes never turn the glow off; that belongs to GlowAnimationConfig.
 */
@NotNullByDefault
public record GlowColorConfig(int durationTicks, @Unmodifiable List<GlowColorKeyframe> keyframes) {
    public GlowColorConfig {
        if (durationTicks <= 0)
            throw new IllegalArgumentException("Glow color durationTicks must be positive");
        if (keyframes == null || keyframes.isEmpty())
            throw new IllegalArgumentException("Glow color must contain at least one keyframe");

        keyframes = List.copyOf(keyframes);
        int previousTick = -1;
        for (GlowColorKeyframe keyframe : keyframes) {
            if (keyframe.tick() <= previousTick || keyframe.tick() >= durationTicks)
                throw new IllegalArgumentException("Glow color keyframes must be increasing and within durationTicks");
            previousTick = keyframe.tick();
        }
        if (keyframes.getFirst().tick() != 0)
            throw new IllegalArgumentException("The first glow color keyframe must start at tick 0");
    }

    public ChatColor colorAt(int elapsedTicks) {
        final int tick = Math.floorMod(elapsedTicks, durationTicks);
        ChatColor color = keyframes.getFirst().color();
        for (int i = 1; i < keyframes.size(); i++) {
            final GlowColorKeyframe frame = keyframes.get(i);
            if (frame.tick() > tick)
                break;
            color = frame.color();
        }
        return color;
    }
}
