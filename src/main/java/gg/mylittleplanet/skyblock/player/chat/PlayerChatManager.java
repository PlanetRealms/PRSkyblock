package gg.mylittleplanet.skyblock.player.chat;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.chat.config.ChatConfig;
import gg.mylittleplanet.skyblock.player.event.chat.MLPPlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.player.event.chat.MLPPlayerChatPreProcessEvent;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageAcknowledgeEvent;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageSendEvent;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerChatManager {
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final Cache<UUID, String> messageCache = CacheBuilder.newBuilder()
            .expireAfterWrite(ChatConfig.CHAT_SPAM_COOLDOWN.get(), TimeUnit.MILLISECONDS)
            .build();

    /**
     * Send a message from a player to all servers.
     * This method also parses PlaceholderAPI placeholders + [item].
     *
     * @param player         Player who is sending this message
     * @param allowedViewers Viewers who are allowed to see this message. If empty, all players can see this message.
     * @param message        Message to send
     */
    public void sendMessage(@NotNull Player player,
                                   @NotNull Set<@NotNull UUID> allowedViewers,
                                   @NotNull String message) {
        if (ChatConfig.REGEX_PATTERNS.get().stream()
                .anyMatch(pattern -> pattern.matcher(message).find())
        ) {
            player.sendMessage(ColorUtils.color(MLPMessages.MESSAGE_FILTERED.get()));
            return;
        }

        if (!player.hasPermission("mlp.admin.chat.bypass")) {
            final String previousMessage = this.messageCache.getIfPresent(player.getUniqueId());
            if (message.equalsIgnoreCase(previousMessage)) {
                player.sendMessage(ColorUtils.color(MLPMessages.DO_NOT_SPAM.get()));
                return;
            }
        }

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (message.contains("[item]") && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_ITEM_IN_HAND_CHAT.get()));
            return;
        }

        if (!player.hasPermission("mlp.admin.chat.bypass")
                && this.cooldownManager.handleActionCooldown(player, "chat-message")
        ) return;

        final MLPPlayer sendingPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());

        final MLPPlayerChatPreProcessEvent chatEvent = new MLPPlayerChatPreProcessEvent(
                sendingPlayer,
                message,
                allowedViewers,
                null,
                ChatConfig.CHAT_FORMAT.get()
        );

        chatEvent.callEvent();

        String processedMessage = chatEvent.getMessage();
        if (processedMessage.isEmpty()) return;
        processedMessage = PlaceholderAPI.setPlaceholders(player, processedMessage);

        final Component messageComponent = getItemHover(itemStack, processedMessage);

        final String logPrefix = chatEvent.getLogPrefix();

        String chatFormat = chatEvent.getFormat();
        chatFormat = PlaceholderAPI.setPlaceholders(player, chatFormat);

        final Component format = ColorUtils.color(
                chatFormat,
                Placeholder.component("message", messageComponent),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("server", INSTANCE.getServerId())
        );

        final int cooldownMillis = PermissionUtils.getAmount(player, "mlp.chat.cooldown", 0);
        this.cooldownManager.addActionCooldown(player, "chat-message", cooldownMillis);
        this.messageCache.put(player.getUniqueId(), message);

        final RemotePlayerChatMessageSendEvent event = new RemotePlayerChatMessageSendEvent(
                player.getUniqueId(),
                logPrefix,
                allowedViewers,
                MiniMessage.miniMessage().serialize(format)
        );
        INSTANCE.getRemoteEventBus().post(event);
        handleRemoteMessage(event);
    }

    /**
     * Handles a remote message, using the event instance.
     * Checks for blocked players as well, and sends {@link MLPPlayerChatMessageSendEvent}.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public static void handleRemoteMessage(@NotNull RemotePlayerChatMessageSendEvent event) {
        final Set<UUID> allowedViewers = event.getAllowedViewers();
        final Component message = MiniMessage.miniMessage().deserialize(event.getMessage());
        final UUID senderId = event.getSourcePlayerId();
        for (Player other : Bukkit.getOnlinePlayers()) {
            final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(other.getUniqueId());
            if (mlpPlayer == null) continue;

            if (mlpPlayer.getBlockedPlayers().contains(senderId)) continue;
            if (!allowedViewers.isEmpty() && !allowedViewers.contains(other.getUniqueId())) continue;

            other.sendMessage(message);
        }

        final String logPrefix = event.getLogPrefix() == null ? "" : event.getLogPrefix();
        DEBUG_LOGGER.info(
                DebugSourceImpl.PLAYER_CHAT,
                logPrefix
                + INSTANCE.getPlayerManager().getPlayerNameByIdSafe(senderId)
                        + ": "
                        + PlainTextComponentSerializer.plainText().serialize(message)
        );

        new MLPPlayerChatMessageSendEvent(event.getSourcePlayerId(), message, allowedViewers).callEvent();
    }

    /**
     * Send a private message from a local player to a possibly remote player.
     * This method also parses PlaceholderAPI placeholders + [item].
     *
     * @param player   Player who sent the message
     * @param targetId Player UUID of the target - must be online, either locally or remotely.
     * @param message  Message to send.
     */
    public void sendPrivateMessage(@NotNull Player player,
                                          @NotNull UUID targetId,
                                          @NotNull String message) {
        if (!this.playerManager.isOnline(targetId)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.get()));
            return;
        }

        String targetServer = this.playerManager.getServerByPlayerId(targetId);
        final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(targetId);
        if (remotePlayer.getBlockedPlayers().contains(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HAS_BLOCKED_YOU.get()));
            return;
        }

        if (ChatConfig.REGEX_PATTERNS.get().stream()
                .anyMatch(pattern -> pattern.matcher(message).find())
        ) {
            player.sendMessage(ColorUtils.color(MLPMessages.MESSAGE_FILTERED.get()));
            return;
        }

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (message.contains("[item]") && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_ITEM_IN_HAND_CHAT.get()));
            return;
        }

        final Component messageComponent = getItemHover(itemStack, message);
        final String targetName = this.playerManager.getPlayerNameByIdSafe(targetId);

        String targetFormatString = ChatConfig.MSG_TARGET_FORMAT.get();
        targetFormatString = PlaceholderAPI.setPlaceholders(player, targetFormatString);

        final Component targetFormat = ColorUtils.color(
                targetFormatString,
                Placeholder.component("message", messageComponent),
                Placeholder.parsed("source_player", player.getName()),
                Placeholder.parsed("source_server", INSTANCE.getServerId()),
                Placeholder.parsed("player", targetName),
                Placeholder.parsed("player_server", targetServer)
        );

        final RemotePlayerPrivateMessageSendEvent event = new RemotePlayerPrivateMessageSendEvent(
                player.getUniqueId(),
                targetId,
                targetServer,
                MiniMessage.miniMessage().serialize(targetFormat),
                MiniMessage.miniMessage().serialize(messageComponent)
        );

        receiveMessage(event);
        INSTANCE.getRemoteEventBus().post(event);
    }

    /**
     * Handles a remote private message, using the event instance.
     * Also handles spying for players that have it enabled.
     * After handling the event, it sends an acknowledgement remote event that
     * serializes the format, but with the target player's placeholders.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public void receiveMessage(@NotNull RemotePlayerPrivateMessageSendEvent event) {
        final String message = event.getRawMessage();

        final Component deserializedMessage = MiniMessage.miniMessage().deserialize(message);
        final UUID sourceId = event.getSourceId();
        final String sourcePlayer = this.playerManager.getPlayerNameByIdSafe(sourceId);
        final String sourceServer = event.getOriginServerId();
        final UUID targetId = event.getTargetId();
        final String targetPlayer = this.playerManager.getPlayerNameByIdSafe(targetId);
        final String targetServer = event.getTargetServer();

        final Component spyFormat = ColorUtils.color(
                ChatConfig.MSG_SPY_FORMAT.get(),
                Placeholder.component("message", deserializedMessage),
                Placeholder.parsed("source_player", sourcePlayer),
                Placeholder.parsed("source_server", sourceServer),
                Placeholder.parsed("target_player", targetPlayer),
                Placeholder.parsed("target_server", targetServer)
        );

        this.playerManager.getValues().stream()
                .filter(mlpPlayer -> {
                    final UUID uuid = mlpPlayer.getPlayerId();
                    return !uuid.equals(sourceId) && !uuid.equals(targetId);
                })
                .filter(chatPlayer -> chatPlayer.isSpying(sourceId) || chatPlayer.isSpying(targetId))
                .forEach(mlpPlayer -> {
                    final Player player = mlpPlayer.getOnlinePlayer();
                    if (player != null)
                        player.sendMessage(spyFormat);
                });

        DEBUG_LOGGER.info(
                DebugSourceImpl.PLAYER_CHAT,
                "[PM] "
                        + sourcePlayer
                        + " -> "
                        + targetPlayer
                        + ": "
                        + PlainTextComponentSerializer.plainText().serialize(deserializedMessage)
        );

        final Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer.getBlockedPlayers().contains(sourceId)) return;

        player.sendMessage(ColorUtils.color(event.getFormattedMessage()));
        mlpPlayer.setLastMessageSender(sourceId);

        String targetFormatString = ChatConfig.MSG_SOURCE_FORMAT.get();
        targetFormatString = PlaceholderAPI.setPlaceholders(player, targetFormatString);

        final Component returnFormat = ColorUtils.color(
                targetFormatString,
                Placeholder.parsed("message", event.getRawMessage()),
                Placeholder.parsed("player", sourcePlayer),
                Placeholder.parsed("server", sourceServer),
                Placeholder.parsed("target", targetPlayer),
                Placeholder.parsed("target_server", targetServer)
        );

        // Send an acknowledgement event, that returns the parsed message from this side.
        final RemotePlayerPrivateMessageAcknowledgeEvent acknowledgeEvent = new RemotePlayerPrivateMessageAcknowledgeEvent(
                sourceId,
                MiniMessage.miniMessage().serialize(returnFormat)
        );

        INSTANCE.getRemoteEventBus().postToServer(acknowledgeEvent, sourceServer);
        acknowledgeReplyEvent(acknowledgeEvent); // in case player is here
    }

    /**
     * Handles an acknowledgement private message event.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public static void acknowledgeReplyEvent(@NotNull RemotePlayerPrivateMessageAcknowledgeEvent event) {
        final Player player = Bukkit.getPlayer(event.getTargetId());
        if (player == null) return;

        player.sendMessage(ColorUtils.color(event.getMessage()));
    }

    private static @NotNull Component getItemHover(@NotNull ItemStack itemStack, @NotNull String source) {
        final Component name = itemStack.displayName();

        return Component.text(source)
                .replaceText(text -> text.matchLiteral("[item]")
                        .replacement(name.color(NamedTextColor.AQUA).hoverEvent(itemStack.asHoverEvent())
                                .append(Component.text(" x" + itemStack.getAmount()))
                        )
                );
    }
}

