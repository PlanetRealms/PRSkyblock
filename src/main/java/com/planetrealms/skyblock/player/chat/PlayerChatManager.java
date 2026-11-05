package com.planetrealms.skyblock.player.chat;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.chat.filter.ChatFilter;
import com.planetrealms.skyblock.player.chat.filter.ai.AiChatFilterManager;
import com.planetrealms.skyblock.player.chat.processor.ChatProcessor;
import com.planetrealms.skyblock.player.event.chat.PRPlayerChatMessageSendEvent;
import com.planetrealms.skyblock.player.event.chat.PRPlayerChatPreProcessEvent;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerChatMessageSendNotification;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageAcknowledgeRequest;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageNotification;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageSendRequest;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.utils.PermissionUtils;
import lombok.Getter;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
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

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerChatManager {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final Cache<UUID, String> messageCache = CacheBuilder.newBuilder()
            .expireAfterAccess(ChatConfig.ANTI_SPAM_COOLDOWN_MS.get(), TimeUnit.MILLISECONDS)
            .build();
    @Getter
    private final AiChatFilterManager aiChatFilterManager;

    public PlayerChatManager() {
        this.aiChatFilterManager = new AiChatFilterManager(INSTANCE.getMongoDatastore());
        this.aiChatFilterManager.loadFilters();
    }

    /**
     * Send a message from a player to all servers.
     * This method also parses PlaceholderAPI placeholders and the configured item token.
     *
     * @param player         Player who is sending this message
     * @param allowedViewers Viewers who are allowed to see this message. If empty, all players can see this message.
     * @param orgMessage     Original message to send
     */
    public void sendMessage(final @NotNull Player player,
                            final @NotNull Set<@NotNull UUID> allowedViewers,
                            final @NotNull String orgMessage) {
        String parsedMsg = orgMessage;
        final boolean antiSpamEnabled = ChatConfig.ANTI_SPAM_ENABLED.get();
        final boolean bypassesChatLimits = player.hasPermission("pr.admin.chat.bypass");

        if (!antiSpamEnabled)
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                    "Anti-spam disabled. player=" + player.getName()
            );
        else if (bypassesChatLimits)
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                    "Skipping anti-spam for bypassed player=" + player.getName()
            );

        if (antiSpamEnabled && !bypassesChatLimits) {
            final String previousMessage = this.messageCache.getIfPresent(player.getUniqueId());
            if (previousMessage != null) {
                final double threshold = ChatConfig.ANTI_SPAM_SIMILARITY_THRESHOLD.get();
                final double similarity = ChatFilter.calculateSimilarity(parsedMsg, previousMessage);
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                        "Anti-spam similarity check: player=" + player.getName()
                                + ", previous=\"" + previousMessage + "\""
                                + ", current=\"" + parsedMsg + "\""
                                + ", similarity=" + similarity
                                + ", threshold=" + threshold
                );

                if (similarity >= threshold) {
                    DEBUG_LOGGER.debug(
                            DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                            "Blocked similar chat message: player=" + player.getName()
                                    + ", similarity=" + similarity
                                    + ", threshold=" + threshold
                    );
                    final String similarityMessage = ChatConfig.ANTI_SPAM_SIMILARITY_MESSAGE.get();
                    player.sendMessage(ColorUtils.color(
                            similarityMessage != null && !similarityMessage.isEmpty()
                                    ? similarityMessage
                                    : PRMessages.DO_NOT_SPAM.get()
                    ));
                    return;
                }
            } else {
                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                        "No previous message cached for similarity check: player=" + player.getName()
                                + ", current=\"" + parsedMsg + "\""
                );
            }
        }

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (ChatProcessor.containsItemToken(player, parsedMsg) && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(PRMessages.NO_ITEM_IN_HAND_CHAT.get()));
            return;
        }

        if (antiSpamEnabled
                && !bypassesChatLimits
                && this.cooldownManager.isOnCooldown(player, "chat-message")
        ) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                    "Blocked chat message due to cooldown: player=" + player.getName()
                            + ", message=\"" + parsedMsg + "\""
            );
            final String cooldownMessage = ChatConfig.ANTI_SPAM_COOLDOWN_MESSAGE.get();
            if (cooldownMessage != null && !cooldownMessage.isEmpty())
                player.sendMessage(ColorUtils.color(cooldownMessage));
            return;
        }

        parsedMsg = ChatFilter.applyCapsFilter(player, parsedMsg);
        parsedMsg = ChatFilter.applyAiFilter(player, parsedMsg);
        parsedMsg = ChatFilter.applyAntiAdvertising(player, parsedMsg);

        final PRPlayer sendingPlayer = playerManager.getFromCache(player.getUniqueId());

        final PRPlayerChatPreProcessEvent chatEvent = new PRPlayerChatPreProcessEvent(
                sendingPlayer,
                parsedMsg,
                allowedViewers,
                null,
                ChatConfig.CHAT_FORMAT.get()
        );

        chatEvent.callEvent();

        String processedMessage = chatEvent.getMessage();
        if (processedMessage.isEmpty()) return;
        processedMessage = PlaceholderAPI.setPlaceholders(player, processedMessage);

        final ChatProcessor.ProcessedChatMessage processed = ChatProcessor.processMessage(
                player,
                itemStack,
                processedMessage
        );

        final String logPrefix = chatEvent.getLogPrefix();

        String chatFormat = chatEvent.getFormat();
        chatFormat = PlaceholderAPI.setPlaceholders(player, chatFormat);

        final Component format = ColorUtils.color(
                chatFormat,
                Placeholder.component("message", processed.finalMessageComponent()),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("server", INSTANCE.getServerId())
        );

        if (antiSpamEnabled) {
            final int cooldownMillis = PermissionUtils.getAmount(
                    player,
                    "pr.chat.cooldown",
                    ChatConfig.ANTI_SPAM_COOLDOWN_MS.get()
            );
            this.cooldownManager.addActionCooldown(player, "chat-message", cooldownMillis);
            this.messageCache.put(player.getUniqueId(), parsedMsg);
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_CHAT_ANTI_SPAM,
                    "Accepted chat message and updated anti-spam state: player=" + player.getName()
                            + ", cooldownMillis=" + cooldownMillis
                            + ", cachedMessage=\"" + parsedMsg + "\""
            );
        }

        final PlayerChatMessageSendNotification event = new PlayerChatMessageSendNotification(
                player.getUniqueId(),
                logPrefix,
                allowedViewers,
                MiniMessage.miniMessage().serialize(format),
                processed.mentionedPlayerNames()
        );
        INSTANCE.getCommunicator().broadcast(event);
        handleRemoteMessage(event);
    }

    /**
     * Handles a remote message, using the event instance.
     * Checks for blocked players as well, and sends {@link PRPlayerChatMessageSendEvent}.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public static void handleRemoteMessage(@NotNull PlayerChatMessageSendNotification event) {
        final Set<UUID> allowedViewers = event.getAllowedViewers();
        final Component message = MiniMessage.miniMessage().deserialize(event.getMessage());
        final UUID senderId = event.getSourcePlayerId();
        final Set<String> mentionedPlayerNames = event.getMentionedPlayerNames();

        for (Player other : Bukkit.getOnlinePlayers()) {
            final PRPlayer prPlayer = playerManager.getFromCache(other.getUniqueId());
            if (prPlayer == null) continue;

            if (prPlayer.getBlockedPlayers().contains(senderId)) continue;
            if (!allowedViewers.isEmpty() && !allowedViewers.contains(other.getUniqueId())) continue;

            final boolean mentioned = mentionedPlayerNames.stream()
                    .anyMatch(name -> name.equalsIgnoreCase(other.getName()));
            final Component viewerMessage = mentioned
                    ? ChatProcessor.highlightMentionForViewer(message, other.getName())
                    : message;

            other.sendMessage(viewerMessage);

            if (mentioned)
                ChatProcessor.playMentionSound(other);
        }

        final String logPrefix = event.getLogPrefix() == null ? "" : event.getLogPrefix();
        DEBUG_LOGGER.info(
                DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                logPrefix
                        + playerManager.getPlayerNameByIdSafe(senderId)
                        + ": "
                        + PlainTextComponentSerializer.plainText().serialize(message)
        );

        new PRPlayerChatMessageSendEvent(event.getSourcePlayerId(), message, allowedViewers).callEvent();
    }

    /**
     * Send a private message from a local player to a possibly remote player.
     * This method also parses PlaceholderAPI placeholders and the configured item token.
     *
     * @param player     Player who sent the message
     * @param targetId   Player UUID of the target - must be online, either locally or remotely.
     * @param orgMessage Original message to send
     */
    public void sendPrivateMessage(final @NotNull Player player,
                                   final @NotNull UUID targetId,
                                   final @NotNull String orgMessage) {
        if (!this.playerManager.isOnline(targetId)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_OFFLINE.get()));
            return;
        }

        String targetServer = this.playerManager.getServerByPlayerId(targetId);
        final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(targetId);
        if (remotePlayer.getBlockedPlayers().contains(player.getUniqueId())) {
            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_HAS_BLOCKED_YOU.get()));
            return;
        }

        String parsedMsg = orgMessage;

        parsedMsg = ChatFilter.applyCapsFilter(player, parsedMsg);
        parsedMsg = ChatFilter.applyAiFilter(player, parsedMsg);
        parsedMsg = ChatFilter.applyAntiAdvertising(player, parsedMsg);

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (ChatProcessor.containsItemToken(player, parsedMsg) && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(PRMessages.NO_ITEM_IN_HAND_CHAT.get()));
            return;
        }

        final ChatProcessor.ProcessedChatMessage processed = ChatProcessor.processMessage(
                player,
                itemStack,
                parsedMsg
        );
        final Component messageComponent = processed.finalMessageComponent();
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

        final PlayerPrivateMessageSendRequest event = new PlayerPrivateMessageSendRequest(
                player.getUniqueId(),
                targetId,
                targetServer,
                MiniMessage.miniMessage().serialize(targetFormat),
                MiniMessage.miniMessage().serialize(messageComponent)
        );

        final PlayerPrivateMessageNotification notification = new PlayerPrivateMessageNotification(
                event.getSourceId(),
                event.getTargetId(),
                event.getTargetServer(),
                event.getRawMessage()
        );
        handlePrivateMessageNotification(notification);
        INSTANCE.getCommunicator().broadcast(notification);

        if (targetServer.equals(INSTANCE.getServerId()))
            receiveMessage(event);
        else
            INSTANCE.getBackendRequestExecutor()
                    .forward(targetServer, event)
                    .whenComplete((delivered, error) -> {
                        if (error != null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                                    "Unable to deliver private message to backend " + targetServer,
                                    error
                            );
                        } else if (!Boolean.TRUE.equals(delivered)) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                                    "Destination backend " + targetServer + " rejected private message"
                            );
                        }
                    });
    }

    /**
     * Notifies servers that a private message was sent for logging and message spying.
     */
    public void handlePrivateMessageNotification(@NotNull PlayerPrivateMessageNotification event) {
        final String message = event.getRawMessage();

        final Component deserializedMessage = MiniMessage.miniMessage().deserialize(message);
        final UUID sourceId = event.getSourceId();
        final String sourcePlayer = this.playerManager.getPlayerNameByIdSafe(sourceId);
        final String sourceServer = event.getOriginInstanceId();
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

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            final UUID uuid = onlinePlayer.getUniqueId();
            if (uuid.equals(sourceId) || uuid.equals(targetId)) continue;

            final PRPlayer prPlayer = this.playerManager.getFromCache(uuid);
            if (prPlayer == null) continue;

            if (prPlayer.isSpying(sourceId) || prPlayer.isSpying(targetId))
                onlinePlayer.sendMessage(spyFormat);
        }

        DEBUG_LOGGER.info(
                DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                "[PM] "
                        + sourcePlayer
                        + " -> "
                        + targetPlayer
                        + ": "
                        + PlainTextComponentSerializer.plainText().serialize(deserializedMessage)
        );

    }

    /**
     * Delivers a forwarded private message to the player on this server.
     * After delivery, it sends the existing acknowledgement event.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public void receiveMessage(@NotNull PlayerPrivateMessageSendRequest event) {
        final String message = event.getRawMessage();

        final Component deserializedMessage = MiniMessage.miniMessage().deserialize(message);
        final UUID sourceId = event.getSourceId();
        final String sourcePlayer = this.playerManager.getPlayerNameByIdSafe(sourceId);
        final String sourceServer = event.getOriginInstanceId();
        final UUID targetId = event.getTargetId();
        final String targetPlayer = this.playerManager.getPlayerNameByIdSafe(targetId);
        final String targetServer = event.getTargetServer();

        final Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer.getBlockedPlayers().contains(sourceId)) return;

        final String plainMessage = PlainTextComponentSerializer.plainText().serialize(deserializedMessage);
        final boolean mentioned = ChatProcessor.containsMention(plainMessage, player.getName());
        final Component formattedMessage = ColorUtils.color(event.getFormattedMessage());
        final Component viewerMessage = mentioned
                ? ChatProcessor.highlightMentionForViewer(formattedMessage, player.getName())
                : formattedMessage;

        player.sendMessage(viewerMessage);
        prPlayer.setLastMessageSender(sourceId);

        if (mentioned)
            ChatProcessor.playMentionSound(player);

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

        final PlayerPrivateMessageAcknowledgeRequest acknowledgeEvent = new PlayerPrivateMessageAcknowledgeRequest(
                sourceId,
                MiniMessage.miniMessage().serialize(returnFormat)
        );

        if (sourceServer.equals(INSTANCE.getServerId())) {
            acknowledgeReplyEvent(acknowledgeEvent);
        } else {
            INSTANCE.getBackendRequestExecutor()
                    .forward(sourceServer, acknowledgeEvent)
                    .whenComplete((acknowledged, error) -> {
                        if (error != null) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                                    "Unable to acknowledge private message to backend " + sourceServer,
                                    error
                            );
                        } else if (!Boolean.TRUE.equals(acknowledged)) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_CHAT_PM_REPLY,
                                    "Private message acknowledgement was not delivered to player " + sourceId
                            );
                        }
                    });
        }
    }

    /**
     * Handles an acknowledgement private message event.
     *
     * @param event Event to use
     * @implNote Internal usage only!
     */
    public static boolean acknowledgeReplyEvent(@NotNull PlayerPrivateMessageAcknowledgeRequest event) {
        final Player player = Bukkit.getPlayer(event.getTargetId());
        if (player == null) {
            return false;
        }

        player.sendMessage(ColorUtils.color(event.getMessage()));
        return true;
    }
}
