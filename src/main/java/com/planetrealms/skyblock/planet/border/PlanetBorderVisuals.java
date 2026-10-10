package com.planetrealms.skyblock.planet.border;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.bukkit.Particle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Settings for the stacked horizontal particle lines of a planet border. */
public record PlanetBorderVisuals(
        boolean particlesEnabled,
        @NotNull Particle particle,
        int intervalTicks,
        int particleRadius,
        double particleSpacing,
        double particleYOffset,
        int verticalLines,
        double verticalSpacing
) {
    public static @NotNull PlanetBorderVisuals defaults() {
        return new PlanetBorderVisuals(
                true, Particle.WAX_ON, 10, 18, 0.5, 1.15, 3, 1.5
        );
    }

    public static @NotNull PlanetBorderVisuals fromJson(@Nullable JsonObject json) {
        final PlanetBorderVisuals defaults = defaults();
        if (json == null) return defaults;

        try {
            final Particle particle = Particle.valueOf(
                    string(json, "particle", defaults.particle.name()).toUpperCase(Locale.ROOT)
            );
            if (particle.getDataType() != Void.class)
                throw new IllegalArgumentException("Particle " + particle.name() + " requires additional data");

            final PlanetBorderVisuals visuals = new PlanetBorderVisuals(
                    bool(json, "particlesEnabled", defaults.particlesEnabled),
                    particle,
                    integer(json, "intervalTicks", defaults.intervalTicks),
                    integer(json, "particleRadius", defaults.particleRadius),
                    number(json, "particleSpacing", defaults.particleSpacing),
                    number(json, "particleYOffset", defaults.particleYOffset),
                    integer(json, "verticalLines", defaults.verticalLines),
                    number(json, "verticalSpacing", defaults.verticalSpacing)
            );

            if (visuals.intervalTicks < 1 || visuals.intervalTicks > 200
                    || visuals.particleRadius < 1 || visuals.particleRadius > 64
                    || !Double.isFinite(visuals.particleSpacing)
                    || visuals.particleSpacing < 0.25 || visuals.particleSpacing > 2
                    || !Double.isFinite(visuals.particleYOffset)
                    || Math.abs(visuals.particleYOffset) > 32
                    || visuals.verticalLines < 1 || visuals.verticalLines > 12
                    || !Double.isFinite(visuals.verticalSpacing)
                    || visuals.verticalSpacing < 0.25 || visuals.verticalSpacing > 8) {
                throw new IllegalArgumentException("Out-of-range planet border particle settings");
            }

            return visuals;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new JsonParseException("Invalid planet border particle settings: " + e.getMessage(), e);
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }

    private static int integer(JsonObject json, String key, int fallback) {
        return json.has(key) ? json.get(key).getAsInt() : fallback;
    }

    private static double number(JsonObject json, String key, double fallback) {
        return json.has(key) ? json.get(key).getAsDouble() : fallback;
    }

    private static String string(JsonObject json, String key, String fallback) {
        return json.has(key) ? json.get(key).getAsString() : fallback;
    }
}
