package com.planetrealms.skyblock.papi;

import me.clip.placeholderapi.PlaceholderAPI;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * Applies configured value transformations to any PlaceholderAPI placeholder.
 * Usage: %prtransform_<placeholder>% (e.g. %prtransform_prvar_name_color%).
 */
@NotNullByDefault
public class PRPlaceholderTransformationsHook extends PlaceholderExpansion {
    @Override
    public String getIdentifier() {
        return "prtransform";
    }

    @Override
    public String getAuthor() {
        return "Wega";
    }

    @Override
    public String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(@Nullable OfflinePlayer player, String params) {
        // Do not allow transformations to expand themselves recursively.
        if (params.isEmpty() || params.startsWith("prtransform_")) return null;

        // %prtransform_pr_planet_level% uses the existing "planet_level" config key.
        final String configKey = params.startsWith("pr_") ? params.substring(3) : params;
        final String rawPlaceholder = "%" + params + "%";
        String value = PlaceholderAPI.setPlaceholders(player, rawPlaceholder);

        // Allow shorthand %prtransform_planet_level% for %pr_planet_level%.
        // Only fall back when the supplied placeholder was not resolved.
        if (!params.startsWith("pr_") && value.equals(rawPlaceholder)) {
            final String prPlaceholder = "%pr_" + params + "%";
            final String prValue = PlaceholderAPI.setPlaceholders(player, prPlaceholder);
            if (!prValue.equals(prPlaceholder)) value = prValue;
        }

        final String transformed = PlaceholderTransformationsConfig.getTransformation(configKey, value);
        return transformed != null ? transformed : value;
    }
}
