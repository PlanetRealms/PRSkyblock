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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
     * Apply Profanity mask to message. Returns masked string.
     */
    public static String applyProfanityMask(@NotNull Player player, @NotNull String message) {
        if (ChatConfig.PROFANITY_MASK_ENABLED.get())
            return message;

        if (player.hasPermission("pr.chat.bypass.profanity"))
            return message;

        final List<String> words = ChatConfig.PROFANITY_MASK_WORDS.get();
        if (words.isEmpty())
            return message;

        final String replacement = ChatConfig.PROFANITY_MASK_REPLACEMENT.get();

        String result = message;
        boolean masked = false;

        for (final String word : words) {
            final Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(word) + "\\b");
            final Matcher matcher = pattern.matcher(result);
            if (matcher.find()) {
                result = matcher.replaceAll(replacement);
                masked = true;
            }
        }

        if (masked) {
            final String warningMsg = ChatConfig.PROFANITY_MASK_MESSAGE.get();
            if (!warningMsg.isEmpty())
                player.sendMessage(ColorUtils.color(warningMsg));

            if (ChatConfig.PROFANITY_MASK_SOUND_ENABLED.get())
                new PRSound(
                        Key.key(ChatConfig.PROFANITY_MASK_SOUND_NAME.get()),
                        ChatConfig.PROFANITY_MASK_SOUND_VOLUME.get().floatValue(),
                        ChatConfig.PROFANITY_MASK_SOUND_PITCH.get().floatValue()
                ).play(player);
        }

        return result;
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
        final String replacement = ChatConfig.ANTI_ADVERTISING_REPLACEMENT.get();

        String result = message;
        boolean masked;

        // Check IPs
        final Matcher ipMatcher = IP_PATTERN.matcher(result);
        final var matchResult = handleMatching(ipMatcher, replacement, whitelist);
        result = matchResult.result();
        masked = matchResult.masked();

        // Check Domains/URLs
        final Matcher urlMatcher = AD_URL_PATTERN.matcher(result);
        final var urlMatchResult = handleMatching(urlMatcher, replacement, whitelist);
        result = urlMatchResult.result();
        masked = masked || urlMatchResult.masked();

        if (masked) {
            final String warningMsg = ChatConfig.ANTI_ADVERTISING_MESSAGE.get();
            if (warningMsg != null && !warningMsg.isEmpty())
                player.sendMessage(ColorUtils.color(warningMsg));

            if (Boolean.TRUE.equals(ChatConfig.ANTI_ADVERTISING_SOUND_ENABLED.get()))
                new PRSound(
                        Key.key(ChatConfig.ANTI_ADVERTISING_SOUND_NAME.get()),
                        ChatConfig.ANTI_ADVERTISING_SOUND_VOLUME.get().floatValue(),
                        ChatConfig.ANTI_ADVERTISING_SOUND_PITCH.get().floatValue()
                ).play(player);
        }

        return result;
    }

    private static MatchResult handleMatching(@NotNull Matcher matcher, @NotNull String replacement, @Nullable List<String> whitelist) {
        boolean masked = false;
        final StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            final String match = matcher.group();
            if (!isWhitelisted(match, whitelist)) {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                masked = true;
            } else {
                matcher.appendReplacement(sb, Matcher.quoteReplacement(match));
            }
        }
        matcher.appendTail(sb);
        return new MatchResult(sb.toString(), masked);
    }

    private record MatchResult(String result, boolean masked) {
    }

    private static boolean isWhitelisted(@NotNull String text, @Nullable List<String> whitelist) {
        if (whitelist == null || whitelist.isEmpty()) return false;
        final String lowerText = text.toLowerCase();
        for (final String item : whitelist) {
            final String lowerItem = item.toLowerCase();
            if (lowerText.contains(lowerItem))
                return true;
        }
        return false;
    }
}
