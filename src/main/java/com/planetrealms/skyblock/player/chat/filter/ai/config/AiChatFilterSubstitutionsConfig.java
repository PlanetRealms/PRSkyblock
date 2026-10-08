package com.planetrealms.skyblock.player.chat.filter.ai.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for deterministic character substitutions used by the AI chat filter.
 *
 * <p>Each configured key is the canonical character. Its values are visually similar,
 * leetspeak or otherwise accepted substitutions. The same mapping is used both when
 * normalizing learned aliases and when building local matcher patterns.</p>
 */
public class AiChatFilterSubstitutionsConfig extends ConfigPropertyClass {

    public AiChatFilterSubstitutionsConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "player/chat/ai_chat_filter_substitutions.yml")));
    }

    public static final ConfigProperty<ChatFilterSubstitutions> SUBSTITUTIONS = new ConfigProperty<>(
            "substitutions",
            config -> {
                final ConfigurationSection section = config.getConfigurationSection("substitutions");
                if (section == null)
                    return new ChatFilterSubstitutions(Map.of(), Map.of());

                final Map<Integer, Set<Integer>> byCanonical = new LinkedHashMap<>();
                final Map<Integer, Integer> canonicalBySubstitution = new HashMap<>();

                for (final String rawCanonical : section.getKeys(false)) {
                    final int canonical = getSingleCodePoint(rawCanonical);
                    final Integer existingCanonicalKey = canonicalBySubstitution.putIfAbsent(
                            canonical,
                            canonical
                    );
                    if (existingCanonicalKey != null && existingCanonicalKey != canonical)
                        throw new IllegalArgumentException(
                                "AI chat filter canonical character '"
                                        + rawCanonical
                                        + "' is already configured as a substitution for another character."
                        );

                    final Set<Integer> substitutions = new LinkedHashSet<>();
                    substitutions.add(canonical);

                    for (final String rawSubstitution : section.getStringList(rawCanonical)) {
                        final int substitution = getSingleCodePoint(rawSubstitution);
                        final Integer existingCanonical = canonicalBySubstitution.putIfAbsent(
                                substitution,
                                canonical
                        );

                        if (existingCanonical != null && existingCanonical != canonical)
                            throw new IllegalArgumentException(
                                    "AI chat filter substitution '"
                                            + rawSubstitution
                                            + "' is configured for multiple canonical characters."
                            );

                        substitutions.add(substitution);
                    }

                    byCanonical.put(canonical, Collections.unmodifiableSet(substitutions));
                }

                return new ChatFilterSubstitutions(
                        Collections.unmodifiableMap(byCanonical),
                        Collections.unmodifiableMap(canonicalBySubstitution)
                );
            }
    );

    private static int getSingleCodePoint(@NotNull final String value) {
        final String normalized = value.toLowerCase(Locale.ROOT);
        if (normalized.codePointCount(0, normalized.length()) != 1)
            throw new IllegalArgumentException(
                    "AI chat filter substitutions must contain exactly one character: " + value
            );

        return normalized.codePointAt(0);
    }

}
