package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.skyblock.player.chat.filter.ai.config.AiChatFilterAliasesConfig;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds deterministic, obfuscation-aware matchers from canonical learned filters.
 */
@UtilityClass
final class AiChatFilterMatcher {
    private static final String INLINE_SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";
    private static final String WORD_SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]+";
    private static final String DIRECT_MESSAGE_PADDING = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";

    static @NotNull Pattern compile(
            @NotNull final String filter,
            @NotNull final Collection<@NotNull String> learnedVariants
    ) {
        final String canonical = filter.toLowerCase(Locale.ROOT).trim();
        final List<String> configuredAliases = AiChatFilterAliasesConfig.CONTEXTUAL_ALIASES.get().get(canonical);

        final List<String> matchSources = Stream.concat(
                        Stream.of(canonical),
                        Stream.concat(
                                configuredAliases == null ? Stream.empty() : configuredAliases.stream(),
                                learnedVariants.stream()
                        )
                )
                .map(source -> source.toLowerCase(Locale.ROOT).trim())
                .filter(source -> !source.isBlank())
                .distinct()
                .toList();

        if (configuredAliases != null)
            return compileContextual(matchSources);

        return Pattern.compile(
                buildBoundedRegex(matchSources),
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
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

    /**
     * Compiles a context-sensitive filter so local matching only handles the complete
     * canonical phrase or an explicitly configured/learned alias. Any additional message
     * context is intentionally left for the AI classifier to interpret.
     */
    private static @NotNull Pattern compileContextual(
            @NotNull final Collection<@NotNull String> matchSources
    ) {
        final String alternatives = matchSources.stream()
                .map(AiChatFilterMatcher::buildCoreRegex)
                .collect(Collectors.joining("|"));

        return Pattern.compile(
                "^" + DIRECT_MESSAGE_PADDING + "(?:" + alternatives + ")" + DIRECT_MESSAGE_PADDING + "$",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        );
    }

    private static @NotNull String buildBoundedRegex(
            @NotNull final Collection<@NotNull String> matchSources
    ) {
        final String alternatives = matchSources.stream()
                .map(AiChatFilterMatcher::buildCoreRegex)
                .collect(Collectors.joining("|"));

        return "(?<![\\p{L}\\p{N}])(?:" + alternatives + ")(?![\\p{L}\\p{N}])";
    }

    private static @NotNull String buildCoreRegex(@NotNull final String filter) {
        final StringBuilder regex = new StringBuilder();
        boolean previousWasLetterOrDigit = false;

        for (int index = 0; index < filter.length(); index++) {
            final char character = filter.charAt(index);

            if (Character.isWhitespace(character)) {
                regex.append(WORD_SEPARATOR);
                previousWasLetterOrDigit = false;
                continue;
            }

            if (previousWasLetterOrDigit)
                regex.append(INLINE_SEPARATOR);

            regex.append(characterPattern(character));
            previousWasLetterOrDigit = Character.isLetterOrDigit(character);
        }

        return regex.toString();
    }

    private static @NotNull String characterPattern(final char character) {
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

    record MaskResult(@NotNull String message, boolean matched) {
    }
}
