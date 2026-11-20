package com.planetrealms.skyblock.planet.region.hud;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress.Entry;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import lombok.experimental.UtilityClass;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Translates requirement metadata into concise, player-facing task content.
 * Computation stays on the Bukkit thread; BetterHud gets cached strings only.
 */
@UtilityClass
public class PlanetRegionTaskPresentation {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    public static PlanetRegionHudState.Task forRequirement(
            String key,
            PlanetRegionConfig region,
            Entry entry,
            RemotePlanetData data,
            RemotePlanetRequirementContext context
    ) {
        final String name = PLAIN.serialize(region.displayName());
        final String period = switch (entry.period()) {
            case ONCE -> "Main";
            case DAILY -> "Daily";
            case WEEKLY -> "Weekly";
        };
        final String title = abbreviate(name, 14) + " · " + period;

        final float progress = Math.clamp(
                PlanetRegionProgress.progress(region.id(), entry, data, context), 0f, 1f
        );
        final int percent = percentOf(progress);

        final var requirement = entry.requirement().requirement();
        final double target = PlanetRegionProgress.targetValue(entry);
        final String amount;
        if (target > 0) {
            final double current = PlanetRegionProgress.isIncremental(entry)
                    ? PlanetRegionProgress.earnedInPeriod(region.id(), entry, data, context)
                    : requirement.getCurrentValue(context) instanceof Number n ? n.doubleValue() : 0d;
            amount = formatNumber(displayedCurrent(current, target, percent))
                    + " / " + formatNumber(target);
        } else {
            // Non-numeric requirements cannot truthfully display a 'current / goal'.
            amount = percent == 100 ? "COMPLETE" : "IN PROGRESS";
        }

        final String description = description(
                requirement.getNotMetDescription(),
                requirement.getPlaceholders(),
                requirement.getCurrentValueString(context)
        );
        final String legacyLine = name + " - " + period + " #" + (entry.index() + 1)
                + " - " + amount + " " + percent + "%";

        return new PlanetRegionHudState.Task(
                key, legacyLine, title, abbreviate(description, 29), amount, percent
        );
    }

    /**
     * Reuses the requirement's configured 'what to do' description, not its
     * internal type/index. Remove the status tick and any redundant trailing
     * current/goal suffix; the bar supplies current/goal separately.
     */
    public static String description(
            String template, Map<String, String> placeholders, String currentValue
    ) {
        final String cleanTemplate = template.replaceAll(
                "\\s*\\([^()]*<requirement_amount>[^()]*\\)(?=\\s*(?:</[^>]+>\\s*)*$)", ""
        );
        final List<TagResolver> resolvers = new ArrayList<>();
        for (final Map.Entry<String, String> entry : placeholders.entrySet()) {
            resolvers.add(Placeholder.parsed(entry.getKey(), entry.getValue()));
        }
        resolvers.add(Placeholder.parsed("requirement_amount", currentValue));

        final String rendered = PLAIN.serialize(
                ColorUtils.color(cleanTemplate, resolvers.toArray(TagResolver[]::new))
        );
        final String text = rendered.replaceFirst("^[\\s✔✘✖✗✓☑•\\-]+", "").strip();
        return text.isBlank() ? "Complete the task" : text;
    }

    /**
     * The authoritative completion state can say a daily/weekly challenge is
     * complete even if its current lifetime-stat delta is zero (e.g. after
     * reload). In that case the amount and the full progress bar must agree.
     */
    static double displayedCurrent(double current, double target, int percent) {
        if (percent >= 100) return target;
        return Math.clamp(current, 0d, target);
    }

    static int percentOf(float progress) {
        final int rounded = Math.clamp(Math.round(Math.clamp(progress, 0f, 1f) * 100f), 0, 100);
        // Do not display 100% while the requirement is technically unfinished.
        return rounded == 100 && progress < 1f ? 99 : rounded;
    }

    static String abbreviate(String value, int maxChars) {
        if (value.codePointCount(0, value.length()) <= maxChars) return value;
        final int end = value.offsetByCodePoints(0, maxChars - 1);
        return value.substring(0, end) + "…";
    }

    static String formatNumber(double value) {
        if (Math.rint(value) == value)
            return NumberFormat.getIntegerInstance(Locale.US).format(value);
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
