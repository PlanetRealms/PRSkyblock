package com.planetrealms.skyblock.player.chat.processor;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.transformations.ChatTransformationManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class ChatProcessor {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://\\S+|www\\.\\S+", Pattern.CASE_INSENSITIVE);

    public record ProcessedChatMessage(
            @NotNull Component finalMessageComponent,
            @NotNull Set<String> mentionedPlayerNames
    ) {}

    public static @NotNull ProcessedChatMessage processMessage(@Nullable Player sender,
                                                                 @NotNull ItemStack itemStack,
                                                                 @NotNull String rawMessage) {
        // Step 1: Apply transformations (emoji shortcuts) if enabled
        String transformedText = rawMessage;
        if (Boolean.TRUE.equals(ChatConfig.TRANSFORMATIONS_ENABLED.get())) {
            for (ChatTransformationManager.TransformationGroup group : ChatTransformationManager.getGroups()) {
                if (group.permission().isEmpty() || (sender != null && sender.hasPermission(group.permission()))) {
                    for (Map.Entry<String, String> entry : group.mappings().entrySet()) {
                        transformedText = transformedText.replace(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        // Step 2: Extract mentions (@username) if enabled
        Set<String> mentionedPlayerNames = new HashSet<>();
        if (Boolean.TRUE.equals(ChatConfig.MENTIONS_ENABLED.get())) {
            String mentionPerm = ChatConfig.MENTIONS_PERMISSION.get();
            if (mentionPerm == null || mentionPerm.isEmpty() || (sender != null && sender.hasPermission(mentionPerm))) {
                Set<String> allOnlineNames = INSTANCE.getPlayerManager().getAllOnlinePlayerNames();
                for (String name : allOnlineNames) {
                    Pattern mentionPattern = Pattern.compile("(?i)@" + Pattern.quote(name) + "\\b");
                    if (mentionPattern.matcher(transformedText).find()) {
                        mentionedPlayerNames.add(name);
                    }
                }
            }
        }

        // Step 3: Build component with [item], @mentions, and clickable links
        Component component = buildComponent(sender, itemStack, transformedText, mentionedPlayerNames);

        return new ProcessedChatMessage(component, mentionedPlayerNames);
    }

    private static @NotNull Component buildComponent(@Nullable Player sender,
                                                      @NotNull ItemStack itemStack,
                                                      @NotNull String text,
                                                      @NotNull Set<String> mentionedPlayerNames) {
        Component root = Component.empty();

        // Split text by tokens for [item], @mentions, and URLs
        // We will parse in sequential chunks
        int index = 0;
        int length = text.length();

        while (index < length) {
            // Find earliest occurrence of [item], @mention, or URL
            int itemIndex = text.indexOf("[item]", index);

            int nextMentionIndex = -1;
            String matchedMentionName = null;
            if (!mentionedPlayerNames.isEmpty()) {
                for (String name : mentionedPlayerNames) {
                    Pattern p = Pattern.compile("(?i)@" + Pattern.quote(name) + "\\b");
                    Matcher m = p.matcher(text);
                    if (m.find(index)) {
                        int matchStart = m.start();
                        if (nextMentionIndex == -1 || matchStart < nextMentionIndex) {
                            nextMentionIndex = matchStart;
                            matchedMentionName = name;
                        }
                    }
                }
            }

            int nextUrlIndex = -1;
            String matchedUrl = null;
            if (Boolean.TRUE.equals(ChatConfig.LINKS_ENABLED.get())) {
                String linkPerm = ChatConfig.LINKS_PERMISSION.get();
                if (linkPerm == null || linkPerm.isEmpty() || (sender != null && sender.hasPermission(linkPerm))) {
                    Matcher urlMatcher = URL_PATTERN.matcher(text);
                    if (urlMatcher.find(index)) {
                        nextUrlIndex = urlMatcher.start();
                        matchedUrl = urlMatcher.group();
                    }
                }
            }

            // Determine which match is first
            int firstMatch = -1;
            String matchType = null;

            if (itemIndex != -1 && (firstMatch == -1 || itemIndex < firstMatch)) {
                firstMatch = itemIndex;
                matchType = "ITEM";
            }
            if (nextMentionIndex != -1 && (firstMatch == -1 || nextMentionIndex < firstMatch)) {
                firstMatch = nextMentionIndex;
                matchType = "MENTION";
            }
            if (nextUrlIndex != -1 && (firstMatch == -1 || nextUrlIndex < firstMatch)) {
                firstMatch = nextUrlIndex;
                matchType = "URL";
            }

            if (firstMatch == -1) {
                // No remaining matches, append remaining plain text
                root = root.append(Component.text(text.substring(index)));
                break;
            }

            // Append text prior to match
            if (firstMatch > index) {
                root = root.append(Component.text(text.substring(index, firstMatch)));
            }

            if ("ITEM".equals(matchType)) {
                Component name = itemStack.displayName();
                Component itemComponent = name.color(NamedTextColor.AQUA)
                        .hoverEvent(itemStack.asHoverEvent())
                        .append(Component.text(" x" + itemStack.getAmount()));
                root = root.append(itemComponent);
                index = firstMatch + "[item]".length();
            } else if ("MENTION".equals(matchType) && matchedMentionName != null) {
                String highlightFormat = ChatConfig.MENTIONS_HIGHLIGHT_FORMAT.get();
                if (highlightFormat == null || highlightFormat.isEmpty()) {
                    highlightFormat = "<yellow><b>@<player></b></yellow>";
                }
                Component mentionComponent = ColorUtils.color(
                        highlightFormat,
                        Placeholder.parsed("player", matchedMentionName)
                );
                root = root.append(mentionComponent);

                // Skip @ + name length
                Pattern p = Pattern.compile("(?i)@" + Pattern.quote(matchedMentionName) + "\\b");
                Matcher m = p.matcher(text);
                if (m.find(firstMatch)) {
                    index = m.end();
                } else {
                    index = firstMatch + 1 + matchedMentionName.length();
                }
            } else if ("URL".equals(matchType) && matchedUrl != null) {
                String linkFormat = ChatConfig.LINKS_FORMAT.get();
                if (linkFormat == null || linkFormat.isEmpty()) {
                    linkFormat = "<blue><underlined>{domain}</underlined></blue>";
                }
                String linkHover = ChatConfig.LINKS_HOVER.get();
                if (linkHover == null || linkHover.isEmpty()) {
                    linkHover = "<gray>Click to open <underlined>{url}</underlined></gray>";
                }

                String urlWithProtocol = matchedUrl;
                if (!urlWithProtocol.startsWith("http://") && !urlWithProtocol.startsWith("https://")) {
                    urlWithProtocol = "https://" + urlWithProtocol;
                }

                String domain = extractDomain(matchedUrl);

                String formattedLink = linkFormat.replace("{domain}", domain).replace("{url}", matchedUrl);
                String formattedHover = linkHover.replace("{domain}", domain).replace("{url}", matchedUrl);

                Component urlComponent = ColorUtils.color(formattedLink)
                        .clickEvent(ClickEvent.openUrl(urlWithProtocol))
                        .hoverEvent(HoverEvent.showText(ColorUtils.color(formattedHover)));

                root = root.append(urlComponent);
                index = firstMatch + matchedUrl.length();
            }
        }

        return root;
    }

    private static @NotNull String extractDomain(@NotNull String url) {
        String cleanUrl = url;
        if (cleanUrl.startsWith("http://")) cleanUrl = cleanUrl.substring(7);
        else if (cleanUrl.startsWith("https://")) cleanUrl = cleanUrl.substring(8);

        int slashIndex = cleanUrl.indexOf('/');
        if (slashIndex != -1) {
            cleanUrl = cleanUrl.substring(0, slashIndex);
        }

        int colonIndex = cleanUrl.indexOf(':');
        if (colonIndex != -1) {
            cleanUrl = cleanUrl.substring(0, colonIndex);
        }

        return cleanUrl;
    }

    public static void playMentionSound(@NotNull Player target) {
        if (!Boolean.TRUE.equals(ChatConfig.MENTIONS_ENABLED.get())) return;
        if (!Boolean.TRUE.equals(ChatConfig.MENTIONS_SOUND_ENABLED.get())) return;

        String soundName = ChatConfig.MENTIONS_SOUND_NAME.get();
        if (soundName == null || soundName.isEmpty()) return;

        double volume = ChatConfig.MENTIONS_SOUND_VOLUME.get() != null ? ChatConfig.MENTIONS_SOUND_VOLUME.get() : 1.0;
        double pitch = ChatConfig.MENTIONS_SOUND_PITCH.get() != null ? ChatConfig.MENTIONS_SOUND_PITCH.get() : 1.0;

        try {
            target.playSound(target.getLocation(), Sound.valueOf(soundName.toUpperCase().replace('.', '_')), (float) volume, (float) pitch);
        } catch (IllegalArgumentException e) {
            target.playSound(target.getLocation(), soundName, (float) volume, (float) pitch);
        }
    }
}
