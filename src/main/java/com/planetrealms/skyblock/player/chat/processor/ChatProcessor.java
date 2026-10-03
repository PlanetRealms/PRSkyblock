package com.planetrealms.skyblock.player.chat.processor;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.config.TransformationGroup;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public final class ChatProcessor {
    // FIXME configurable!
    private static final String ITEM_TOKEN = "[item]";

    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://\\S+|www\\.\\S+",
            Pattern.CASE_INSENSITIVE
    );

    private ChatProcessor() {
    }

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

    private static @NotNull String applyTransformations(
            final @NotNull Player sender,
            final @NotNull String rawMessage
    ) {
        String transformedText = rawMessage;

        for (final TransformationGroup group : ChatConfig.TRANSFORMATIONS_GROUPS.get()) {
            if (!hasPermission(sender, group.permission()))
                continue;

            for (final Map.Entry<String, String> entry : group.mappings().entrySet())
                transformedText = transformedText.replace(entry.getKey(), entry.getValue());
        }

        return transformedText;
    }

    private static @NotNull Set<String> findMentionedPlayers(
            final @NotNull Player sender,
            final @NotNull String text
    ) {
        if (!ChatConfig.MENTIONS_ENABLED.get())
            return Set.of();

        if (!hasPermission(sender, ChatConfig.MENTIONS_PERMISSION.get()))
            return Set.of();

        final Set<String> mentionedPlayerNames = new HashSet<>();
        final Set<String> onlinePlayerNames = INSTANCE.getPlayerManager().getOnlinePlayers(true).keySet();
        

        for (final String playerName : onlinePlayerNames) {
            final Pattern mentionPattern = createMentionPattern(playerName);

            if (mentionPattern.matcher(text).find())
                mentionedPlayerNames.add(playerName);
        }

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

        final boolean linksEnabled = ChatConfig.LINKS_ENABLED.get()
                && hasPermission(sender, ChatConfig.LINKS_PERMISSION.get());


        int index = 0;

        while (index < text.length()) {
            final TokenMatch match = findNextMatch(
                    text,
                    index,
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

                case MENTION -> createMentionComponent(match.value(), ChatConfig.MENTIONS_HIGHLIGHT_FORMAT.get());

                case URL ->
                        createUrlComponent(match.value(), ChatConfig.LINKS_FORMAT.get(), ChatConfig.LINKS_HOVER.get());
            };

            root = root.append(matchedComponent);
            index = match.end();
        }

        return root;
    }

    private static @Nullable TokenMatch findNextMatch(
            final @NotNull String text,
            final int startIndex,
            final @NotNull Map<String, Pattern> mentionPatterns,
            final boolean linksEnabled
    ) {
        TokenMatch nextMatch = null;

        final int itemIndex = text.indexOf(ITEM_TOKEN, startIndex);

        if (itemIndex != -1) {
            nextMatch = new TokenMatch(
                    MatchType.ITEM,
                    itemIndex,
                    itemIndex + ITEM_TOKEN.length(),
                    null
            );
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
        return ColorUtils.color(
                format,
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
                "(?i)@" + Pattern.quote(playerName) + "\\b"
        );
    }

    private static boolean hasPermission(
            final @NotNull Player player,
            final @Nullable String permission
    ) {
        return permission == null
                || permission.isBlank()
                || player.hasPermission(permission);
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

    public static void playMentionSound(final @NotNull Player target) {
        if (!ChatConfig.MENTIONS_ENABLED.get()
                || !ChatConfig.MENTIONS_SOUND_ENABLED.get())
            return;

        new PRSound(
                Key.key(ChatConfig.MENTIONS_SOUND_NAME.get()),
                ChatConfig.MENTIONS_SOUND_VOLUME.get().floatValue(),
                ChatConfig.MENTIONS_SOUND_PITCH.get().floatValue()
        ).play(target);
    }
}