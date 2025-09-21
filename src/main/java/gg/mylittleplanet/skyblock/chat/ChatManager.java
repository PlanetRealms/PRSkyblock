package gg.mylittleplanet.skyblock.chat;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.chat.config.ChatConfig;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerPrivateMessageEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// This data manager is to store the last message the player received,
// for the /reply command.
public class ChatManager extends DataMapManager<UUID, UUID> {

    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final int cooldown = ChatConfig.CHAT_COOLDOWN.get();

    public void sendMessage(@NotNull Player player, @NotNull String message) {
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

        if (!player.hasPermission("mlp.chat.bypass")
                && !this.cooldownManager.addAndHandleActionCooldown(player, "chat-message", this.cooldown)
        ) return;

        final Component messageComponent = this.getItemHover(itemStack, message);

        final Component format = ColorUtils.color(ChatConfig.CHAT_FORMAT.get(),
                Placeholder.component("message", messageComponent),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("server", INSTANCE.getServerId()),
                this.papiTag(player)
        );

        for (Player other : Bukkit.getOnlinePlayers()) {
            final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(other.getUniqueId());
            if (mlpPlayer == null) continue;

            if (mlpPlayer.getBlockedPlayers().contains(other.getUniqueId())) continue;

            other.sendMessage(format);
        }

        this.cooldownManager.addActionCooldown(player, "chat-message", this.cooldown);

        final RemotePlayerChatMessageSendEvent event = new RemotePlayerChatMessageSendEvent(
                player.getUniqueId(),
                MiniMessage.miniMessage().serialize(format)
        );
        INSTANCE.getRemoteEventBus().post(event);
    }

    public void sendPrivateMessage(@NotNull Player player, @NotNull UUID targetId, @NotNull String targetName, @NotNull String message) {
        final RemotePlayerData remotePlayer = this.playerManager.getRemotePlayerData(targetId);
        if (remotePlayer == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.get()));
            return;
        }

        String targetServer = this.playerManager.getServerByPlayerId(targetId);
        if (targetServer == null)
            targetServer = INSTANCE.getServerId();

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

        final Component messageComponent = this.getItemHover(itemStack, message);

        final Component format = ColorUtils.color(
                ChatConfig.MSG_SOURCE_FORMAT.get(),
                Placeholder.component("message", messageComponent),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("server", INSTANCE.getServerId()),
                Placeholder.parsed("target", targetName),
                Placeholder.parsed("target_server", targetServer)
        );

        player.sendMessage(format);

        final RemotePlayerPrivateMessageEvent event = new RemotePlayerPrivateMessageEvent(
                player.getUniqueId(),
                targetId,
                targetServer,
                MiniMessage.miniMessage().serialize(messageComponent)
        );

        this.receiveMessage(event);
        INSTANCE.getRemoteEventBus().post(event);
    }

    public void receiveMessage(@NotNull RemotePlayerPrivateMessageEvent event) {
        final String message = event.getMessage();

        final Component deserializedMessage = MiniMessage.miniMessage().deserialize(message);
        final String sourcePlayer = this.playerManager.getPlayerNameById(event.getSourceId());
        final String sourceServer = event.getInstanceId();
        final String targetPlayer = this.playerManager.getPlayerNameById(event.getTargetId());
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
                .filter(MLPPlayer::isSpying)
                .forEach(mlpPlayer -> {
                    final Player player = mlpPlayer.getOnlinePlayer();
                    if (player != null)
                        player.sendMessage(spyFormat);
                });

        final Player player = Bukkit.getPlayer(event.getTargetId());
        if (player == null) return;

        final Component format = ColorUtils.color(
                ChatConfig.MSG_TARGET_FORMAT.get(),
                Placeholder.component("message", deserializedMessage),
                Placeholder.parsed("source_player", sourcePlayer),
                Placeholder.parsed("source_server", sourceServer),
                Placeholder.parsed("player", targetPlayer),
                Placeholder.parsed("player_server", targetServer)
        );

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer.getBlockedPlayers().contains(event.getSourceId())) return;

        player.sendMessage(format);
        this.add(player.getUniqueId(), event.getSourceId());
    }

    /**
     * Creates a tag resolver capable of resolving PlaceholderAPI tags for a given player.
     *
     * @param player the player
     * @return the tag resolver
     */
    private @NotNull TagResolver papiTag(@NotNull OfflinePlayer player) {
        return TagResolver.resolver("papi", (argumentQueue, context) -> {
            // Get the string placeholder that they want to use.
            final String papiPlaceholder = argumentQueue.popOr("papi tag requires an argument").value();

            // Then get PAPI to parse the placeholder for the given player.
            final String parsedPlaceholder = PlaceholderAPI.setPlaceholders(player, '%' + papiPlaceholder + '%');

            // We need to turn this ugly legacy string into a nice component.
            final Component componentPlaceholder = LegacyComponentSerializer.legacySection().deserialize(parsedPlaceholder);

            // Finally, return the tag instance to insert the placeholder!
            return Tag.selfClosingInserting(componentPlaceholder);
        });
    }

    private @NotNull Component getItemHover(@NotNull ItemStack itemStack, @NotNull String source) {
        final Component name = itemStack.displayName();

        return Component.text(source)
                .replaceText(text -> text.matchLiteral("[item]")
                        .replacement(name.color(NamedTextColor.AQUA).hoverEvent(itemStack.asHoverEvent()))
                );
    }
}

