package com.planetrealms.skyblock.player.glow.config;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * One repeating animation. A single keyframe represents a static glow.
 * The last keyframe's color is held until the cycle restarts.
 */
@NotNullByDefault
public record GlowConfig(int durationTicks, @Unmodifiable List<GlowKeyframe> keyframes) {

    public GlowConfig {
        if (durationTicks <= 0)
            throw new IllegalArgumentException("Glow animation durationTicks must be positive");
        if (keyframes.isEmpty())
            throw new IllegalArgumentException("Glow animation must contain at least one keyframe");

        keyframes = List.copyOf(keyframes);
        int previousTick = -1;
        for (GlowKeyframe keyframe : keyframes) {
            if (keyframe.tick() <= previousTick || keyframe.tick() >= durationTicks)
                throw new IllegalArgumentException("Glow keyframes must be strictly increasing and inside durationTicks");
            previousTick = keyframe.tick();
        }
        if (keyframes.getFirst().tick() != 0)
            throw new IllegalArgumentException("The first glow keyframe must start at tick 0");
    }

    public @Nullable ChatColor colorAt(int elapsedTicks) {
        final int tick = Math.floorMod(elapsedTicks, durationTicks);
        @Nullable ChatColor color = keyframes.getFirst().color();
        for (int i = 1; i < keyframes.size(); i++) {
            final GlowKeyframe keyframe = keyframes.get(i);
            if (keyframe.tick() > tick)
                break;
            color = keyframe.color();
        }
        return color;
    }
}
