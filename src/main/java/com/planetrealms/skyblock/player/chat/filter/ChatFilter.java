package com.planetrealms.skyblock.player.chat.filter;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import org.bukkit.Sound;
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
    public static double calculateSimilarity(@NotNull String s1, @NotNull String s2) {
        String str1 = s1.toLowerCase().trim();
        String str2 = s2.toLowerCase().trim();
        if (str1.equals(str2)) return 1.0;
        int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0) return 1.0;

        int distance = computeLevenshteinDistance(str1, str2);
        return 1.0 - ((double) distance / maxLength);
    }

    private static int computeLevenshteinDistance(String s1, String s2) {
        int[] costs = new int[s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) {
            int lastValue = i;
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0) {
                    costs[j] = j;
                } else if (j > 0) {
                    int newValue = costs[j - 1];
                    if (s1.charAt(i - 1) != s2.charAt(j - 1)) {
                        newValue = Math.min(Math.min(newValue, lastValue), costs[j]) + 1;
                    }
                    costs[j - 1] = lastValue;
                    lastValue = newValue;
                }
            }
            if (i > 0) costs[s2.length()] = lastValue;
        }
        return costs[s2.length()];
    }

    /**
     * Apply Caps filter to message. Returns modified string.
     */
    public static String applyCapsFilter(@Nullable Player player, @NotNull String message) {
        if (!Boolean.TRUE.equals(ChatConfig.CAPS_FILTER_ENABLED.get())) {
            return message;
        }
        if (player != null && player.hasPermission("pr.chat.bypass.caps")) {
            return message;
        }

        int minLen = ChatConfig.CAPS_FILTER_MIN_LENGTH.get() != null ? ChatConfig.CAPS_FILTER_MIN_LENGTH.get() : 5;
        if (message.length() < minLen) {
            return message;
        }

        double threshold = ChatConfig.CAPS_FILTER_PERCENTAGE_THRESHOLD.get() != null ? ChatConfig.CAPS_FILTER_PERCENTAGE_THRESHOLD.get() : 0.6;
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
            if (player != null) {
                String msg = ChatConfig.CAPS_FILTER_MESSAGE.get();
                if (msg != null && !msg.isEmpty()) {
                    player.sendMessage(ColorUtils.color(msg));
                }
                if (Boolean.TRUE.equals(ChatConfig.CAPS_FILTER_SOUND_ENABLED.get())) {
                    playSound(player, ChatConfig.CAPS_FILTER_SOUND_NAME.get(), ChatConfig.CAPS_FILTER_SOUND_VOLUME.get(), ChatConfig.CAPS_FILTER_SOUND_PITCH.get());
                }
            }
            return message.toLowerCase();
        }

        return message;
    }

    /**
     * Apply Profanity mask to message. Returns masked string.
     */
    public static String applyProfanityMask(@Nullable Player player, @NotNull String message) {
        if (!Boolean.TRUE.equals(ChatConfig.PROFANITY_MASK_ENABLED.get())) {
            return message;
        }
        if (player != null && player.hasPermission("pr.chat.bypass.profanity")) {
            return message;
        }

        List<String> words = ChatConfig.PROFANITY_MASK_WORDS.get();
        if (words == null || words.isEmpty()) {
            return message;
        }

        String replacement = ChatConfig.PROFANITY_MASK_REPLACEMENT.get();
        if (replacement == null || replacement.isEmpty()) {
            replacement = "***";
        }

        String result = message;
        boolean masked = false;

        for (String word : words) {
            Pattern pattern = Pattern.compile("(?i)\\b" + Pattern.quote(word) + "\\b");
            Matcher matcher = pattern.matcher(result);
            if (matcher.find()) {
                result = matcher.replaceAll(replacement);
                masked = true;
            }
        }

        if (masked && player != null) {
            String warningMsg = ChatConfig.PROFANITY_MASK_MESSAGE.get();
            if (warningMsg != null && !warningMsg.isEmpty()) {
                player.sendMessage(ColorUtils.color(warningMsg));
            }
            if (Boolean.TRUE.equals(ChatConfig.PROFANITY_MASK_SOUND_ENABLED.get())) {
                playSound(player, ChatConfig.PROFANITY_MASK_SOUND_NAME.get(), ChatConfig.PROFANITY_MASK_SOUND_VOLUME.get(), ChatConfig.PROFANITY_MASK_SOUND_PITCH.get());
            }
        }

        return result;
    }

    /**
     * Apply Anti-advertising mask to message. Returns masked string.
     */
    public static String applyAntiAdvertising(@Nullable Player player, @NotNull String message) {
        if (!Boolean.TRUE.equals(ChatConfig.ANTI_ADVERTISING_ENABLED.get())) {
            return message;
        }
        if (player != null && player.hasPermission("pr.chat.bypass.advertising")) {
            return message;
        }

        List<String> whitelist = ChatConfig.ANTI_ADVERTISING_WHITELIST.get();
        String replacement = ChatConfig.ANTI_ADVERTISING_REPLACEMENT.get();
        if (replacement == null || replacement.isEmpty()) {
            replacement = "***";
        }

        String result = message;
        boolean masked = false;

        // Check IPs
        Matcher ipMatcher = IP_PATTERN.matcher(result);
        StringBuffer sb = new StringBuffer();
        while (ipMatcher.find()) {
            String match = ipMatcher.group();
            if (!isWhitelisted(match, whitelist)) {
                ipMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                masked = true;
            } else {
                ipMatcher.appendReplacement(sb, Matcher.quoteReplacement(match));
            }
        }
        ipMatcher.appendTail(sb);
        result = sb.toString();

        // Check Domains/URLs
        Matcher urlMatcher = AD_URL_PATTERN.matcher(result);
        sb = new StringBuffer();
        while (urlMatcher.find()) {
            String match = urlMatcher.group();
            if (!isWhitelisted(match, whitelist)) {
                urlMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
                masked = true;
            } else {
                urlMatcher.appendReplacement(sb, Matcher.quoteReplacement(match));
            }
        }
        urlMatcher.appendTail(sb);
        result = sb.toString();

        if (masked && player != null) {
            String warningMsg = ChatConfig.ANTI_ADVERTISING_MESSAGE.get();
            if (warningMsg != null && !warningMsg.isEmpty()) {
                player.sendMessage(ColorUtils.color(warningMsg));
            }
            if (Boolean.TRUE.equals(ChatConfig.ANTI_ADVERTISING_SOUND_ENABLED.get())) {
                playSound(player, ChatConfig.ANTI_ADVERTISING_SOUND_NAME.get(), ChatConfig.ANTI_ADVERTISING_SOUND_VOLUME.get(), ChatConfig.ANTI_ADVERTISING_SOUND_PITCH.get());
            }
        }

        return result;
    }

    private static boolean isWhitelisted(@NotNull String text, @Nullable List<String> whitelist) {
        if (whitelist == null || whitelist.isEmpty()) return false;
        String lowerText = text.toLowerCase();
        for (String item : whitelist) {
            String lowerItem = item.toLowerCase();
            if (lowerText.contains(lowerItem)) {
                return true;
            }
        }
        return false;
    }

    private static void playSound(@NotNull Player player, @Nullable String soundName, @Nullable Double volume, @Nullable Double pitch) {
        if (soundName == null || soundName.isEmpty()) return;
        float v = volume != null ? volume.floatValue() : 1.0f;
        float p = pitch != null ? pitch.floatValue() : 1.0f;
        try {
            player.playSound(player.getLocation(), Sound.valueOf(soundName.toUpperCase().replace('.', '_')), v, p);
        } catch (IllegalArgumentException e) {
            player.playSound(player.getLocation(), soundName, v, p);
        }
    }
}
