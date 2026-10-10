package com.planetrealms.skyblock.planet.border;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.bukkit.Particle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Display settings belonging to a single planet border (default or upgraded).
 * Omitted settings use conservative defaults.
 */
public record PlanetBorderVisuals(
        boolean particlesEnabled,
        @NotNull Particle particle,
        int intervalTicks,
        int particleRadius,
        double particleSpacing,
        double particleYOffset,
        boolean displaysEnabled,
        int displayRadius,
        int maxDisplays,
        double displayYOffset,
        float displayScale,
        @Nullable ConfigItemBuilder item
) {
    public static @NotNull PlanetBorderVisuals defaults() {
        return new PlanetBorderVisuals(
                true, Particle.WAX_ON, 10, 18, 0.5, 1.15,
                true, 12, 24, 1.4, 0.8f, null
        );
    }

    public static @NotNull PlanetBorderVisuals fromJson(
            @Nullable JsonObject json,
            @NotNull JsonDeserializationContext context
    ) {
        final PlanetBorderVisuals defaults = defaults();
        if (json == null) return defaults;

        try {
            final Particle particle = Particle.valueOf(
                    string(json, "particle", defaults.particle.name()).toUpperCase(Locale.ROOT)
            );
            if (particle.getDataType() != Void.class)
                throw new IllegalArgumentException("Particle " + particle.name() + " requires additional data");

            final ConfigItemBuilder item = json.has("item") && !json.get("item").isJsonNull()
                    ? context.deserialize(json.get("item"), ConfigItemBuilder.class)
                    : null;

            final PlanetBorderVisuals visuals = new PlanetBorderVisuals(
                    bool(json, "particlesEnabled", defaults.particlesEnabled),
                    particle,
                    integer(json, "intervalTicks", defaults.intervalTicks),
                    integer(json, "particleRadius", defaults.particleRadius),
                    number(json, "particleSpacing", defaults.particleSpacing),
                    number(json, "particleYOffset", defaults.particleYOffset),
                    bool(json, "displaysEnabled", defaults.displaysEnabled),
                    integer(json, "displayRadius", defaults.displayRadius),
                    integer(json, "maxDisplays", defaults.maxDisplays),
                    number(json, "displayYOffset", defaults.displayYOffset),
                    (float) number(json, "displayScale", defaults.displayScale),
                    item
            );

            if (visuals.intervalTicks < 1 || visuals.intervalTicks > 200
                    || visuals.particleRadius < 1 || visuals.particleRadius > 64
                    || !Double.isFinite(visuals.particleSpacing)
                    || visuals.particleSpacing < 0.25 || visuals.particleSpacing > 2
                    || !Double.isFinite(visuals.particleYOffset)
                    || Math.abs(visuals.particleYOffset) > 32
                    || visuals.displayRadius < 1 || visuals.displayRadius > 48
                    || visuals.maxDisplays < 1 || visuals.maxDisplays > 128
                    || !Double.isFinite(visuals.displayYOffset)
                    || Math.abs(visuals.displayYOffset) > 32
                    || !Float.isFinite(visuals.displayScale)
                    || visuals.displayScale <= 0 || visuals.displayScale > 4) {
                throw new IllegalArgumentException("Out-of-range planet border visuals settings");
            }

            return visuals;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new JsonParseException("Invalid planet border visuals: " + e.getMessage(), e);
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
