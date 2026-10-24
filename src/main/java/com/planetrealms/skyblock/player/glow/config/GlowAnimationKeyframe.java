package com.planetrealms.skyblock.player.glow.config;

/** Visibility keyframe: false hides the outline without changing its color. */
public record GlowAnimationKeyframe(int tick, boolean visible) {
    public GlowAnimationKeyframe {
        if (tick < 0)
            throw new IllegalArgumentException("Glow animation keyframe tick cannot be negative");
    }
}
