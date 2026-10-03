package com.planetrealms.skyblock.player.chat.filter.ai;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds deterministic, obfuscation-aware matchers from canonical learned filters.
 */
@UtilityClass
final class AiChatFilterMatcher {
    private static final String INLINE_SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";
    private static final String WORD_SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]+";

    static @NotNull Pattern compile(@NotNull final String filter) {
        final String canonical = filter.toLowerCase(Locale.ROOT).trim();
        final StringBuilder regex = new StringBuilder("(?<![\\p{L}\\p{N}])");

        boolean previousWasLetterOrDigit = false;
        for (int index = 0; index < canonical.length(); index++) {
            final char character = canonical.charAt(index);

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

        regex.append("(?![\\p{L}\\p{N}])");
        return Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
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
