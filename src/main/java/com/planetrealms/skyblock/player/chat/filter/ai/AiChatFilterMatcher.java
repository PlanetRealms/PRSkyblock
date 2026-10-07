package com.planetrealms.skyblock.player.chat.filter.ai;

import com.planetrealms.skyblock.player.chat.filter.ai.config.AiChatFilterAliasesConfig;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.text.Normalizer;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Builds deterministic, obfuscation-aware matchers from canonical filters and scoped aliases.
 */
@UtilityClass
final class AiChatFilterMatcher {
    private static final String SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";
    private static final String REQUIRED_SEPARATOR = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]+";
    private static final String DIRECT_MESSAGE_PADDING = "[\\p{Z}\\s\\p{P}\\p{S}_\\u200B-\\u200D\\uFEFF]*";

    static @NotNull Pattern compile(
            @NotNull final String filter,
            @NotNull final Collection<@NotNull String> learnedAliases
    ) {
        final String canonical = filter.toLowerCase(Locale.ROOT).trim();
        final List<String> configuredAliases = AiChatFilterAliasesConfig.CONTEXTUAL_ALIASES.get().get(canonical);

        final Set<String> sources = new LinkedHashSet<>();
        sources.add(canonical);
        if (configuredAliases != null)
            configuredAliases.stream()
                    .map(AiChatFilterMatcher::normalizeAlias)
                    .filter(alias -> !alias.isBlank())
                    .forEach(sources::add);

        learnedAliases.stream()
                .map(AiChatFilterMatcher::normalizeAlias)
                .filter(alias -> !alias.isBlank())
                .forEach(sources::add);

        final String alternatives = sources.stream()
                .map(AiChatFilterMatcher::buildCoreRegex)
                .collect(Collectors.joining("|"));

        final String regex = configuredAliases == null
                ? "(?<![\\p{L}\\p{N}])(?:"
                        + alternatives
                        + ")(?!(?:[\\p{L}\\p{N}]|[\\p{P}\\p{S}_]+[\\p{L}\\p{N}]))"
                : "^" + DIRECT_MESSAGE_PADDING + "(?:" + alternatives + ")" + DIRECT_MESSAGE_PADDING + "$";

        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    static @NotNull String normalizeAlias(@NotNull final String value) {
        final String normalized = Normalizer.normalize(value, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);

        final StringBuilder alias = new StringBuilder();
        normalized.codePoints().forEach(codePoint -> {
            final int mapped = normalizeKnownSubstitution(codePoint);
            if (Character.isLetterOrDigit(mapped))
                alias.appendCodePoint(mapped);
        });

        return alias.toString();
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

    private static @NotNull String buildCoreRegex(@NotNull final String source) {
        final StringBuilder regex = new StringBuilder();
        boolean previousWasLetterOrDigit = false;

        for (int index = 0; index < source.length(); index++) {
            final char character = source.charAt(index);

            if (Character.isWhitespace(character)) {
                regex.append(REQUIRED_SEPARATOR);
                previousWasLetterOrDigit = false;
                continue;
            }

            if (previousWasLetterOrDigit)
                regex.append(SEPARATOR);

            final String characterPattern = characterPattern(character);
            regex.append("(?:").append(characterPattern).append(")+");
            previousWasLetterOrDigit = Character.isLetterOrDigit(character);
        }

        return regex.toString();
    }

    private static int normalizeKnownSubstitution(final int codePoint) {
        return switch (codePoint) {
            case '0', 'ο', 'о' -> 'o';
            case '1', '!', 'і', 'ι', 'ӏ' -> 'i';
            case '3', '€', 'е', 'ε' -> 'e';
            case '4', '@', 'а', 'α' -> 'a';
            case '5', '$', 'ѕ' -> 's';
            case '7', 'τ' -> 't';
            case 'с' -> 'c';
            case 'к', 'κ' -> 'k';
            case 'р', 'ρ' -> 'p';
            case 'х', 'χ' -> 'x';
            case 'у' -> 'y';
            case 'ν' -> 'v';
            case 'υ' -> 'u';
            default -> codePoint;
        };
    }

    private static @NotNull String characterPattern(final char character) {
        return switch (Character.toLowerCase(character)) {
            case 'a' -> "[aàáâãäå@4аα]";
            case 'c' -> "[cçс]";
            case 'e' -> "[eèéêë3€еε]";
            case 'i' -> "[iìíîï1!іιӏ]";
            case 'k' -> "[kкκ]";
            case 'o' -> "[oòóôõö0оο]";
            case 'p' -> "[pрρ]";
            case 's' -> "[sš$5ѕ]";
            case 't' -> "[tť7τ]";
            case 'u' -> "[uùúûüυ]";
            case 'v' -> "[vν]";
            case 'x' -> "[xхχ]";
            case 'y' -> "[yу]";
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
