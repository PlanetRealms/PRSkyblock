package com.planetrealms.skyblock.player.chat.filter.ai.config;

import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

public record ChatFilterSubstitutions(
        @NotNull Map<Integer, Set<Integer>> byCanonical,
        @NotNull Map<Integer, Integer> canonicalBySubstitution
) {

    public int normalize(final int codePoint) {
        return this.canonicalBySubstitution.getOrDefault(codePoint, codePoint);
    }

    public @NotNull Set<Integer> getAlternatives(final int canonical) {
        return this.byCanonical.getOrDefault(canonical, Set.of(canonical));
    }
}
