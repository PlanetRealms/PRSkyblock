package com.planetrealms.skyblock.player.chat.filter;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.text.similarity.LevenshteinDistance;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class ChatFilter {
    private static final Pattern IP_PATTERN = Pattern.compile("\\b(?:[0-9]{1,3}\\.){3}[0-9]{1,3}\\b");
    private static final Pattern AD_URL_PATTERN = Pattern.compile("(?:https?://)?(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}(?:/\\S*)?", Pattern.CASE_INSENSITIVE);

    /**
     * Calculate Levenshtein similarity between two strings (0.0 to 1.0)
     */
    public static double calculateSimilarity(final @NotNull String s1, final @NotNull String s2) {
        final String str1 = s1.toLowerCase().trim();
        final String str2 = s2.toLowerCase().trim();
        if (str1.equals(str2)) return 1.0;
        final int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0) return 1.0;

        final int distance = LevenshteinDistance.getDefaultInstance().apply(str1, str2);
        return 1.0 - ((double) distance / maxLength);
    }

    /**
     * Apply Caps filter to message. Returns modified string.
     */
    public static String applyCapsFilter(final @NotNull Player player, final @NotNull String message) {
        if (!ChatConfig.CAPS_FILTER_ENABLED.get())
            return message;

        if (player.hasPermission("pr.chat.bypass.caps"))
            return message;

        final int minLen = ChatConfig.CAPS_FILTER_MIN_LENGTH.get() != null ? ChatConfig.CAPS_FILTER_MIN_LENGTH.get() : 5;
        if (message.length() < minLen)
            return message;

        final double threshold = ChatConfig.CAPS_FILTER_PERCENTAGE_THRESHOLD.get() != null ? ChatConfig.CAPS_FILTER_PERCENTAGE_THRESHOLD.get() : 0.6;
        int upperCount = 0;
        int letterCount = 0;

        for (char c : message.toCharArray()) {
            if (Character.isLetter(c)) {
                letterCount++;
                if (Character.isUpperCase(c)) {
                    upperCount++;
                }
            }
        }

        if (letterCount > 0 && ((double) upperCount / letterCount) >= threshold) {
            final String msg = ChatConfig.CAPS_FILTER_MESSAGE.get();
            if (msg != null && !msg.isEmpty())
                player.sendMessage(ColorUtils.color(msg));

            if (ChatConfig.CAPS_FILTER_SOUND_ENABLED.get())
                new PRSound(
                        Key.key(ChatConfig.CAPS_FILTER_SOUND_NAME.get()),
                        ChatConfig.CAPS_FILTER_SOUND_VOLUME.get().floatValue(),
                        ChatConfig.CAPS_FILTER_SOUND_PITCH.get().floatValue()
                ).play(player);

            return message.toLowerCase();
        }

        return message;
    }

    /**
     * Applies already learned AI filters synchronously and queues unknown messages for asynchronous classification.
     */
    public static @NotNull String applyAiFilter(final @NotNull Player player, final @NotNull String message) {
        return INSTANCE.getPlayerChatManager().getAiChatFilterManager().filter(player, message);
    }

    /**
     * Apply Anti-advertising mask to message. Returns masked string.
     */
    public static String applyAntiAdvertising(@NotNull Player player, @NotNull String message) {
        if (!ChatConfig.ANTI_ADVERTISING_ENABLED.get())
            return message;

        if (player.hasPermission("pr.chat.bypass.advertising"))
            return message;

        final List<String> whitelist = ChatConfig.ANTI_ADVERTISING_WHITELIST.get();
        final char replacementCharacter = getReplacementCharacter(ChatConfig.ANTI_ADVERTISING_REPLACEMENT_CHARACTER.get());

        String result = message;
        boolean masked;

        final Matcher ipMatcher = IP_PATTERN.matcher(result);
        final var matchResult = handleMatching(ipMatcher, replacementCharacter, whitelist);
        result = matchResult.result();
        masked = matchResult.masked();

        final Matcher urlMatcher = AD_URL_PATTERN.matcher(result);
        final var urlMatchResult = handleMatching(urlMatcher, replacementCharacter, whitelist);
        result = urlMatchResult.result();
        masked = masked || urlMatchResult.masked();

        if (masked) {
            final String warningMsg = ChatConfig.ANTI_ADVERTISING_MESSAGE.get();
            if (warningMsg != null && !warningMsg.isEmpty())
                player.sendMessage(ColorUtils.color(warningMsg));

            if (ChatConfig.ANTI_ADVERTISING_SOUND_ENABLED.get())
                new PRSound(
                        Key.key(ChatConfig.ANTI_ADVERTISING_SOUND_NAME.get()),
                        ChatConfig.ANTI_ADVERTISING_SOUND_VOLUME.get().floatValue(),
                        ChatConfig.ANTI_ADVERTISING_SOUND_PITCH.get().floatValue()
                ).play(player);
        }

        return result;
    }

    private static MatchResult handleMatching(
            @NotNull Matcher matcher,
            final char replacementCharacter,
            @Nullable List<String> whitelist
    ) {
        boolean masked = false;
        final StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            final String match = matcher.group();
            if (isWhitelisted(match, whitelist)) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(match));
                continue;
            }

            matcher.appendReplacement(
                    result,
                    Matcher.quoteReplacement(maskAdvertisingMatch(match, replacementCharacter))
            );
            masked = true;
        }
        matcher.appendTail(result);
        return new MatchResult(result.toString(), masked);
    }

    private static @NotNull String maskAdvertisingMatch(
            @NotNull final String match,
            final char replacementCharacter
    ) {
        final StringBuilder masked = new StringBuilder(match.length());
        for (int index = 0; index < match.length(); index++) {
            final char character = match.charAt(index);
            masked.append(character == '.' ? '.' : replacementCharacter);
        }
        return masked.toString();
    }

    private static boolean isWhitelisted(@NotNull String text, @Nullable List<String> whitelist) {
        if (whitelist == null || whitelist.isEmpty())
            return false;

        final String normalizedText = normalizeAdvertTarget(text);
        for (final String item : whitelist) {
            final String normalizedItem = normalizeAdvertTarget(item);
            if (normalizedText.equals(normalizedItem) || normalizedText.startsWith(normalizedItem + "/"))
                return true;
        }
        return false;
    }

    private static @NotNull String normalizeAdvertTarget(@NotNull final String text) {
        String normalized = text.toLowerCase(Locale.ROOT).trim();
        if (normalized.startsWith("https://"))
            normalized = normalized.substring("https://".length());
        else if (normalized.startsWith("http://"))
            normalized = normalized.substring("http://".length());

        while (normalized.endsWith("/"))
            normalized = normalized.substring(0, normalized.length() - 1);

        return normalized;
    }

    private static char getReplacementCharacter(@Nullable final String configured) {
        return configured == null || configured.isEmpty() ? '*' : configured.charAt(0);
    }

    private record MatchResult(String result, boolean masked) {
    }
}
