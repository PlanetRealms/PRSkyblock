package com.planetrealms.skyblock.player.glow.config;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

/**
 * A repeating visibility pattern independent of the selected glow color.
 * No selected animation means continuously visible (steady).
 */
@NotNullByDefault
public record GlowAnimationConfig(int durationTicks, @Unmodifiable List<GlowAnimationKeyframe> keyframes) {
    public GlowAnimationConfig {
        if (durationTicks <= 0)
            throw new IllegalArgumentException("Glow animation durationTicks must be positive");
        if (keyframes == null || keyframes.isEmpty())
            throw new IllegalArgumentException("Glow animation must contain at least one keyframe");

        keyframes = List.copyOf(keyframes);
        int previousTick = -1;
        for (GlowAnimationKeyframe keyframe : keyframes) {
            if (keyframe.tick() <= previousTick || keyframe.tick() >= durationTicks)
                throw new IllegalArgumentException("Glow animation keyframes must be increasing and within durationTicks");
            previousTick = keyframe.tick();
        }
        if (keyframes.getFirst().tick() != 0)
            throw new IllegalArgumentException("The first glow animation keyframe must start at tick 0");
    }

    public boolean visibleAt(int elapsedTicks) {
        final int tick = Math.floorMod(elapsedTicks, durationTicks);
        boolean visible = keyframes.getFirst().visible();
        for (int i = 1; i < keyframes.size(); i++) {
            final GlowAnimationKeyframe frame = keyframes.get(i);
            if (frame.tick() > tick)
                break;
            visible = frame.visible();
        }
        return visible;
    }
}
