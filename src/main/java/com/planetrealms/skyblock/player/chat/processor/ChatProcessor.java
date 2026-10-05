package com.planetrealms.skyblock.player.chat.processor;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.config.TransformationGroup;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public final class ChatProcessor {
    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://\\S+|www\\.\\S+",
            Pattern.CASE_INSENSITIVE
    );

    public record ProcessedChatMessage(
            @NotNull Component finalMessageComponent,
            @NotNull Set<String> mentionedPlayerNames
    ) {
    }

    private enum MatchType {
        ITEM,
        MENTION,
        URL
    }

    private record TokenMatch(
            @NotNull MatchType type,
            int start,
            int end,
            @Nullable String value
    ) {
    }

    public static @NotNull ProcessedChatMessage processMessage(
            final @NotNull Player sender,
            final @NotNull ItemStack itemStack,
            final @NotNull String rawMessage
    ) {
        final String transformedText = applyTransformations(sender, rawMessage);
        final Set<String> mentionedPlayerNames = findMentionedPlayers(sender, transformedText);
        final Component component = buildComponent(
                sender,
                itemStack,
                transformedText,
                mentionedPlayerNames
        );

        return new ProcessedChatMessage(component, mentionedPlayerNames);
    }

    /**
     * Applies the configured mention highlight to one viewer's own mention only.
     * The shared chat component intentionally keeps mentions unformatted so every
     * recipient can receive a viewer-specific rendering.
     */
    public static @NotNull Component highlightMentionForViewer(
            @NotNull final Component message,
            @NotNull final String playerName
    ) {
        final TextReplacementConfig replacement = TextReplacementConfig.builder()
                .match(createMentionPattern(playerName))
                .replacement(createMentionComponent(playerName, ChatConfig.MENTIONS_HIGHLIGHT_FORMAT.get()))
                .build();

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_CHAT_MENTION,
                "Applying viewer-specific mention highlight: target=" + playerName
        );
        return message.replaceText(replacement);
    }

    public static boolean containsMention(
            @NotNull final String text,
            @NotNull final String playerName
    ) {
        return createMentionPattern(playerName).matcher(text).find();
    }

    public static boolean containsItemToken(
            @NotNull final Player player,
            @NotNull final String text
    ) {
        return player.hasPermission("pr.chat.item") && text.contains(getItemToken());
    }

    public static @NotNull String getItemToken() {
        return getConfiguredValue(ChatConfig.ITEM_TOKEN.get(), "[item]");
    }

    public static @NotNull String getMentionCharacter() {
        return getConfiguredValue(ChatConfig.MENTIONS_CHARACTER.get(), "@");
    }

    private static @NotNull String applyTransformations(
            final @NotNull Player sender,
            final @NotNull String rawMessage
    ) {
        String transformedText = rawMessage;
        boolean transformed = false;

        for (final TransformationGroup group : ChatConfig.TRANSFORMATIONS_GROUPS.get()) {
            final var groupPerm = group.permission();
            if (groupPerm != null && !groupPerm.isEmpty() && !sender.hasPermission(groupPerm)) {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CHAT_TRANSFORMATIONS,
                        "Skipping transformation group without permission: player=" + sender.getName()
                                + ", group=" + group.name()
                                + ", permission=" + group.permission()
                );
                continue;
            }

            for (final Map.Entry<String, String> entry : group.mappings().entrySet()) {
                if (!transformedText.contains(entry.getKey()))
                    continue;

                final String before = transformedText;
                transformedText = transformedText.replace(entry.getKey(), entry.getValue());
                transformed = true;

                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CHAT_TRANSFORMATIONS,
                        "Applied chat transformation: player=" + sender.getName()
                                + ", group=" + group.name()
                                + ", mapping=\"" + entry.getKey() + "\" -> \"" + entry.getValue() + "\""
                                + ", before=\"" + before + "\""
                                + ", after=\"" + transformedText + "\""
                );
            }
        }

        if (!transformed)
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_TRANSFORMATIONS,
                    "No chat transformations matched: player=" + sender.getName()
                            + ", message=\"" + rawMessage + "\""
            );

        return transformedText;
    }

    private static @NotNull Set<String> findMentionedPlayers(
            final @NotNull Player sender,
            final @NotNull String text
    ) {
        if (!ChatConfig.MENTIONS_ENABLED.get()) {
            DEBUG_LOGGER.debug(DebugSourceImpl.PLAYER_CHAT_MENTION, "Mentions disabled. player=" + sender.getName());
            return Set.of();
        }

        if (!sender.hasPermission("pr.chat.mentions")) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_MENTION,
                    "Skipping mentions without permission: player=" + sender.getName()
            );
            return Set.of();
        }

        final Set<String> mentionedPlayerNames = new HashSet<>();
        final Set<String> onlinePlayerNames = INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .map(RemotePlayerData::getPlayerName)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_CHAT_MENTION,
                "Scanning chat mentions: sender=" + sender.getName()
                        + ", onlinePlayers=" + onlinePlayerNames
                        + ", message=\"" + text + "\""
        );

        for (final String playerName : onlinePlayerNames) {
            final Pattern mentionPattern = createMentionPattern(playerName);

            if (mentionPattern.matcher(text).find()) {
                mentionedPlayerNames.add(playerName);
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CHAT_MENTION,
                        "Detected chat mention: sender=" + sender.getName()
                                + ", target=" + playerName
                                + ", message=\"" + text + "\""
                );
            }
        }

        if (mentionedPlayerNames.isEmpty())
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_MENTION,
                    "No mentions detected: sender=" + sender.getName()
                            + ", message=\"" + text + "\""
            );
        else
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_MENTION,
                    "Finished mention detection: sender=" + sender.getName()
                            + ", mentionedPlayers=" + mentionedPlayerNames
            );

        return Set.copyOf(mentionedPlayerNames);
    }

    private static @NotNull Component buildComponent(
            final @NotNull Player sender,
            final @NotNull ItemStack itemStack,
            final @NotNull String text,
            final @NotNull Set<String> mentionedPlayerNames
    ) {
        Component root = Component.empty();

        final Map<String, Pattern> mentionPatterns = createMentionPatterns(mentionedPlayerNames);
        final String itemToken = getItemToken();
        final boolean itemEnabled = sender.hasPermission("pr.chat.item");
        final boolean linksConfigured = ChatConfig.LINKS_ENABLED.get();
        final boolean hasLinksPermission = sender.hasPermission("pr.chat.links");
        final boolean linksEnabled = linksConfigured && hasLinksPermission;

        if (!linksConfigured)
            DEBUG_LOGGER.debug(DebugSourceImpl.PLAYER_CHAT_LINKS_FILTER, "Chat links disabled. player=" + sender.getName());
        else if (!hasLinksPermission)
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_LINKS_FILTER,
                    "Chat links unavailable without permission: player=" + sender.getName()
            );

        boolean linkMatched = false;
        int index = 0;

        while (index < text.length()) {
            final TokenMatch match = findNextMatch(
                    text,
                    index,
                    itemToken,
                    itemEnabled,
                    mentionPatterns,
                    linksEnabled
            );

            if (match == null) {
                root = root.append(Component.text(text.substring(index)));
                break;
            }

            if (match.start() > index)
                root = root.append(Component.text(text.substring(index, match.start())));

            final Component matchedComponent = switch (match.type()) {
                case ITEM -> createItemComponent(itemStack);

                case MENTION -> {
                    final String mentionText = text.substring(match.start(), match.end());
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_CHAT_MENTION,
                            "Keeping mention plain in shared component: target=" + match.value()
                                    + ", text=\"" + mentionText + "\""
                    );
                    yield Component.text(mentionText);
                }

                case URL -> {
                    linkMatched = true;
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_CHAT_LINKS_FILTER,
                            "Detected chat link: player=" + sender.getName()
                                    + ", url=\"" + match.value() + "\""
                    );
                    yield createUrlComponent(match.value(), ChatConfig.LINKS_FORMAT.get(), ChatConfig.LINKS_HOVER.get());
                }
            };

            root = root.append(matchedComponent);
            index = match.end();
        }

        if (linksEnabled && !linkMatched)
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_LINKS_FILTER,
                    "No chat links detected: player=" + sender.getName()
                            + ", message=\"" + text + "\""
            );

        return root;
    }

    private static @Nullable TokenMatch findNextMatch(
            final @NotNull String text,
            final int startIndex,
            @NotNull final String itemToken,
            final boolean itemEnabled,
            final @NotNull Map<String, Pattern> mentionPatterns,
            final boolean linksEnabled
    ) {
        TokenMatch nextMatch = null;

        if (itemEnabled && !itemToken.isEmpty()) {
            final int itemIndex = text.indexOf(itemToken, startIndex);
            if (itemIndex != -1) {
                nextMatch = new TokenMatch(
                        MatchType.ITEM,
                        itemIndex,
                        itemIndex + itemToken.length(),
                        null
                );
            }
        }

        for (final Map.Entry<String, Pattern> entry : mentionPatterns.entrySet()) {
            final Matcher matcher = entry.getValue().matcher(text);

            if (!matcher.find(startIndex))
                continue;

            if (nextMatch == null || matcher.start() < nextMatch.start()) {
                nextMatch = new TokenMatch(
                        MatchType.MENTION,
                        matcher.start(),
                        matcher.end(),
                        entry.getKey()
                );
            }
        }

        if (linksEnabled) {
            final Matcher matcher = URL_PATTERN.matcher(text);

            if (matcher.find(startIndex)
                    && (nextMatch == null || matcher.start() < nextMatch.start())) {
                nextMatch = new TokenMatch(
                        MatchType.URL,
                        matcher.start(),
                        matcher.end(),
                        matcher.group()
                );
            }
        }

        return nextMatch;
    }

    private static @NotNull Component createItemComponent(
            final @NotNull ItemStack itemStack
    ) {
        return itemStack.displayName()
                .color(NamedTextColor.AQUA)
                .hoverEvent(itemStack.asHoverEvent())
                .append(Component.text(" x" + itemStack.getAmount()));
    }

    private static @NotNull Component createMentionComponent(
            final @NotNull String playerName,
            final @NotNull String format
    ) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_CHAT_MENTION,
                "Rendering viewer-specific chat mention: target=" + playerName
                        + ", format=\"" + format + "\""
        );
        return ColorUtils.color(
                format,
                Placeholder.unparsed("mention", getMentionCharacter()),
                Placeholder.unparsed("player", playerName)
        );
    }

    private static @NotNull Component createUrlComponent(
            final @NotNull String url,
            final @NotNull String format,
            final @NotNull String hoverFormat
    ) {
        final String urlWithProtocol = addProtocolIfMissing(url);
        final String domain = extractDomain(url);

        final String formattedLink = format
                .replace("{domain}", domain)
                .replace("{url}", url);

        final String formattedHover = hoverFormat
                .replace("{domain}", domain)
                .replace("{url}", url);

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_CHAT_LINKS_FILTER,
                "Rendering chat link: url=\"" + url
                        + "\", destination=\"" + urlWithProtocol
                        + "\", domain=\"" + domain + "\""
        );

        return ColorUtils.color(formattedLink)
                .clickEvent(ClickEvent.openUrl(urlWithProtocol))
                .hoverEvent(HoverEvent.showText(ColorUtils.color(formattedHover)));
    }

    private static @NotNull Map<String, Pattern> createMentionPatterns(
            final @NotNull Set<String> playerNames
    ) {
        final Map<String, Pattern> patterns = new HashMap<>();

        for (final String playerName : playerNames)
            patterns.put(playerName, createMentionPattern(playerName));

        return Map.copyOf(patterns);
    }

    private static @NotNull Pattern createMentionPattern(
            final @NotNull String playerName
    ) {
        return Pattern.compile(
                "(?i)" + Pattern.quote(getMentionCharacter()) + Pattern.quote(playerName) + "\\b"
        );
    }

    private static @NotNull String addProtocolIfMissing(
            final @NotNull String url
    ) {
        //noinspection HttpUrlsUsage
        if (startsWithIgnoreCase(url, "http://") || startsWithIgnoreCase(url, "https://"))
            return url;

        return "https://" + url;
    }

    private static @NotNull String extractDomain(
            final @NotNull String url
    ) {
        final String withoutProtocol;

        //noinspection HttpUrlsUsage
        if (startsWithIgnoreCase(url, "http://"))
            withoutProtocol = url.substring(7);
        else if (startsWithIgnoreCase(url, "https://"))
            withoutProtocol = url.substring(8);
        else
            withoutProtocol = url;

        final int slashIndex = withoutProtocol.indexOf('/');

        final String withoutPath = slashIndex == -1
                ? withoutProtocol
                : withoutProtocol.substring(0, slashIndex);

        final int colonIndex = withoutPath.indexOf(':');

        return colonIndex == -1
                ? withoutPath
                : withoutPath.substring(0, colonIndex);
    }

    private static boolean startsWithIgnoreCase(
            final @NotNull String value,
            final @NotNull String prefix
    ) {
        return value.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private static @NotNull String getConfiguredValue(
            final String configured,
            @NotNull final String fallback
    ) {
        return configured == null || configured.isEmpty() ? fallback : configured;
    }

    public static void playMentionSound(final @NotNull Player target) {
        if (!ChatConfig.MENTIONS_ENABLED.get()) {
            DEBUG_LOGGER.debug(DebugSourceImpl.PLAYER_CHAT_MENTION, "Skipping mention sound because mentions are disabled: target=" + target.getName());
            return;
        }

        if (!ChatConfig.MENTIONS_SOUND_ENABLED.get()) {
            DEBUG_LOGGER.debug(DebugSourceImpl.PLAYER_CHAT_MENTION, "Skipping mention sound because mention sounds are disabled: target=" + target.getName());
            return;
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_CHAT_MENTION,
                "Playing mention sound: target=" + target.getName()
                        + ", sound=" + ChatConfig.MENTIONS_SOUND_NAME.get()
                        + ", volume=" + ChatConfig.MENTIONS_SOUND_VOLUME.get()
                        + ", pitch=" + ChatConfig.MENTIONS_SOUND_PITCH.get()
        );
        new PRSound(
                Key.key(ChatConfig.MENTIONS_SOUND_NAME.get()),
                ChatConfig.MENTIONS_SOUND_VOLUME.get().floatValue(),
                ChatConfig.MENTIONS_SOUND_PITCH.get().floatValue()
        ).play(target);
    }
}
