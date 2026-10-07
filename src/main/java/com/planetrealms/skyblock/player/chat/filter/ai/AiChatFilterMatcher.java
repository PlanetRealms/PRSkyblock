package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.skyblock.player.chat.filter.ai.config.AiChatFilterAliasesConfig;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds deterministic matchers for canonical filters and reusable obfuscation formats learned by the AI.
 */
@UtilityClass
final class AiChatFilterMatcher {
    private static final String DIRECT_MESSAGE_PADDING = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";

    static @NotNull Pattern compile(
            @NotNull final String filter,
            @NotNull final Collection<@NotNull LearnedFormat> learnedFormats
    ) {
        final String canonical = filter.toLowerCase(Locale.ROOT).trim();
        final List<String> configuredAliases = AiChatFilterAliasesConfig.CONTEXTUAL_ALIASES.get().get(canonical);
        final List<String> matchSources = configuredAliases == null
                ? List.of(canonical)
                : Stream.concat(Stream.of(canonical), configuredAliases.stream())
                        .map(source -> source.toLowerCase(Locale.ROOT).trim())
                        .filter(source -> !source.isBlank())
                        .distinct()
                        .toList();

        final LearnedFormat mergedFormat = mergeFormats(learnedFormats);
        final String alternatives = matchSources.stream()
                .flatMap(source -> mergedFormat == null
                        ? Stream.of(buildCoreRegex(source, null))
                        : Stream.of(
                                buildCoreRegex(source, null),
                                buildCoreRegex(source, mergedFormat)
                        ))
                .distinct()
                .collect(Collectors.joining("|"));

        final String regex = configuredAliases == null
                ? "(?<![\\p{L}\\p{N}])(?:"
                        + alternatives
                        + ")(?!(?:[\\p{L}\\p{N}]|[\\p{P}\\p{S}_]+[\\p{L}\\p{N}]))"
                : "^" + DIRECT_MESSAGE_PADDING + "(?:" + alternatives + ")" + DIRECT_MESSAGE_PADDING + "$";

        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /**
     * Derives reusable formatting rules from the exact offending text returned by the AI.
     *
     * <p>Supported learned features are separators inserted between canonical characters,
     * repeated canonical characters and character substitutions such as {@code i -> ?} or
     * {@code e -> €}. Ordinary ASCII alphanumeric typos are not generalized globally.</p>
     */
    static @Nullable LearnedFormat inferFormat(
            @NotNull final String filter,
            @NotNull final String exactMatch
    ) {
        final String canonical = filter.toLowerCase(Locale.ROOT).trim();
        if (canonical.isBlank() || canonical.chars().anyMatch(Character::isWhitespace))
            return null;

        final String observed = exactMatch.trim();
        if (observed.isBlank())
            return null;

        final Set<String> separators = new LinkedHashSet<>();
        final Map<String, Set<String>> substitutions = new LinkedHashMap<>();
        boolean repeatedCharacters = false;
        int observedIndex = 0;

        for (int canonicalIndex = 0; canonicalIndex < canonical.length(); canonicalIndex++) {
            final char canonicalCharacter = canonical.charAt(canonicalIndex);

            if (observedIndex >= observed.length())
                return null;

            if (!charactersEquivalent(canonicalCharacter, observed.charAt(observedIndex))) {
                final char observedCharacter = observed.charAt(observedIndex);

                if (isLearnableSeparator(observedCharacter)
                        && observedIndex + 1 < observed.length()
                        && charactersEquivalent(canonicalCharacter, observed.charAt(observedIndex + 1))) {
                    separators.add(String.valueOf(observedCharacter));
                    observedIndex++;
                } else if (isLearnableSubstitution(observedCharacter)) {
                    substitutions
                            .computeIfAbsent(
                                    String.valueOf(Character.toLowerCase(canonicalCharacter)),
                                    ignored -> new LinkedHashSet<>()
                            )
                            .add(String.valueOf(observedCharacter));
                    observedIndex++;
                    continue;
                } else {
                    return null;
                }
            }

            if (observedIndex >= observed.length()
                    || !charactersEquivalent(canonicalCharacter, observed.charAt(observedIndex)))
                return null;

            observedIndex++;

            final boolean nextCanonicalIsSame = canonicalIndex + 1 < canonical.length()
                    && Character.toLowerCase(canonical.charAt(canonicalIndex + 1))
                    == Character.toLowerCase(canonicalCharacter);
            if (nextCanonicalIsSame)
                continue;

            while (observedIndex < observed.length()
                    && charactersEquivalent(canonicalCharacter, observed.charAt(observedIndex))) {
                repeatedCharacters = true;
                observedIndex++;
            }
        }

        while (observedIndex < observed.length()) {
            final char observedCharacter = observed.charAt(observedIndex);
            if (Character.isLetterOrDigit(observedCharacter))
                return null;
            observedIndex++;
        }

        if (separators.isEmpty() && !repeatedCharacters && substitutions.isEmpty())
            return null;

        final Map<String, Set<String>> immutableSubstitutions = substitutions.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Set.copyOf(entry.getValue())
                ));

        return new LearnedFormat(
                Set.copyOf(separators),
                repeatedCharacters,
                immutableSubstitutions
        );
    }

    static @NotNull MaskResult mask(
            @NotNull final Pattern pattern,
            @NotNull final String message,
            final char replacementCharacter
    ) {
        final Matcher matcher = pattern.matcher(message);
        if (!matcher.find())
            return new MaskResult(message, false);

        matcher.reset();
        final StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(maskMatch(matcher.group(), replacementCharacter))
            );
        }
        matcher.appendTail(result);

        return new MaskResult(result.toString(), true);
    }

    private static @Nullable LearnedFormat mergeFormats(
            @NotNull final Collection<@NotNull LearnedFormat> learnedFormats
    ) {
        if (learnedFormats.isEmpty())
            return null;

        final Set<String> separators = new LinkedHashSet<>();
        final Map<String, Set<String>> substitutions = new LinkedHashMap<>();
        boolean repeatedCharacters = false;

        for (final LearnedFormat format : learnedFormats) {
            separators.addAll(format.separators());
            repeatedCharacters |= format.repeatedCharacters();

            format.substitutions().forEach((canonicalCharacter, replacements) ->
                    substitutions
                            .computeIfAbsent(canonicalCharacter, ignored -> new LinkedHashSet<>())
                            .addAll(replacements)
            );
        }

        final Map<String, Set<String>> immutableSubstitutions = substitutions.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Set.copyOf(entry.getValue())
                ));

        return new LearnedFormat(
                Set.copyOf(separators),
                repeatedCharacters,
                immutableSubstitutions
        );
    }

    private static @NotNull String buildCoreRegex(
            @NotNull final String filter,
            @Nullable final LearnedFormat format
    ) {
        final StringBuilder regex = new StringBuilder();
        boolean previousWasLetterOrDigit = false;

        for (int index = 0; index < filter.length(); index++) {
            final char character = filter.charAt(index);

            if (Character.isWhitespace(character)) {
                regex.append(wordSeparatorRegex(format));
                previousWasLetterOrDigit = false;
                continue;
            }

            if (previousWasLetterOrDigit && format != null && !format.separators().isEmpty())
                regex.append(optionalSeparatorRegex(format.separators()));

            final String characterPattern = characterPattern(character, format);
            if (format != null && format.repeatedCharacters())
                regex.append("(?:").append(characterPattern).append(")+");
            else
                regex.append(characterPattern);

            previousWasLetterOrDigit = Character.isLetterOrDigit(character);
        }

        return regex.toString();
    }

    private static @NotNull String wordSeparatorRegex(@Nullable final LearnedFormat format) {
        if (format == null || format.separators().isEmpty())
            return "\\s+";

        return "(?:\\s+|" + requiredSeparatorRegex(format.separators()) + ")";
    }

    private static @NotNull String optionalSeparatorRegex(
            @NotNull final Collection<@NotNull String> separators
    ) {
        return "(?:" + separatorAlternatives(separators) + ")*";
    }

    private static @NotNull String requiredSeparatorRegex(
            @NotNull final Collection<@NotNull String> separators
    ) {
        return "(?:" + separatorAlternatives(separators) + ")+";
    }

    private static @NotNull String separatorAlternatives(
            @NotNull final Collection<@NotNull String> separators
    ) {
        return separators.stream()
                .map(Pattern::quote)
                .collect(Collectors.joining("|"));
    }

    private static boolean charactersEquivalent(final char canonical, final char observed) {
        return Pattern.compile(
                "^(?:" + baseCharacterPattern(canonical) + ")$",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        ).matcher(String.valueOf(observed)).matches();
    }

    private static boolean isLearnableSeparator(final char character) {
        return !Character.isLetterOrDigit(character) && !Character.isWhitespace(character);
    }

    private static boolean isLearnableSubstitution(final char character) {
        if (Character.isWhitespace(character))
            return false;

        if (!Character.isLetterOrDigit(character))
            return true;

        return character > 127;
    }

    private static @NotNull String characterPattern(
            final char character,
            @Nullable final LearnedFormat format
    ) {
        final String basePattern = baseCharacterPattern(character);
        if (format == null)
            return basePattern;

        final Set<String> learnedSubstitutions = format.substitutions().get(
                String.valueOf(Character.toLowerCase(character))
        );
        if (learnedSubstitutions == null || learnedSubstitutions.isEmpty())
            return basePattern;

        return "(?:"
                + basePattern
                + "|"
                + learnedSubstitutions.stream()
                        .map(Pattern::quote)
                        .collect(Collectors.joining("|"))
                + ")";
    }

    private static @NotNull String baseCharacterPattern(final char character) {
        return switch (Character.toLowerCase(character)) {
            case 'a' -> "[aàáâãäå@4]";
            case 'c' -> "[cç]";
            case 'e' -> "[eèéêë3]";
            case 'i' -> "[iìíîï1!]";
            case 'o' -> "[oòóôõö0]";
            case 's' -> "[sš$5]";
            case 't' -> "[tť7]";
            case 'u' -> "[uùúûü]";
            default -> Pattern.quote(String.valueOf(character));
        };
    }

    private static @NotNull String maskMatch(@NotNull final String match, final char replacementCharacter) {
        final StringBuilder masked = new StringBuilder(match.length());
        for (int index = 0; index < match.length(); index++) {
            final char character = match.charAt(index);
            masked.append(Character.isWhitespace(character) ? character : replacementCharacter);
        }
        return masked.toString();
    }

    record LearnedFormat(
            @NotNull Set<@NotNull String> separators,
            boolean repeatedCharacters,
            @NotNull Map<@NotNull String, @NotNull Set<@NotNull String>> substitutions
    ) {

        @NotNull String id() {
            final String separatorId = this.separators.stream()
                    .flatMapToInt(String::codePoints)
                    .sorted()
                    .mapToObj(codePoint -> Integer.toHexString(codePoint).toUpperCase(Locale.ROOT))
                    .collect(Collectors.joining("-"));
            final String substitutionId = this.substitutions.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(entry -> entry.getKey()
                            + "="
                            + entry.getValue().stream()
                                    .flatMapToInt(String::codePoints)
                                    .sorted()
                                    .mapToObj(codePoint -> Integer.toHexString(codePoint).toUpperCase(Locale.ROOT))
                                    .collect(Collectors.joining("-")))
                    .collect(Collectors.joining(","));

            return "separators="
                    + separatorId
                    + ";repeated="
                    + this.repeatedCharacters
                    + ";substitutions="
                    + substitutionId;
        }
    }

    record MaskResult(@NotNull String message, boolean matched) {
    }
}
