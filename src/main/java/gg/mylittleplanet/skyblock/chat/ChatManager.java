package gg.mylittleplanet.skyblock.chat;

import gg.mylittleplanet.skyblock.chat.config.ChatConfig;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerPrivateMessageEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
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
    private final int cooldown = ChatConfig.CHAT_COOLDOWN.getValue();

    public void sendMessage(@NotNull Player player, @NotNull String message) {
        if (ChatConfig.REGEX_PATTERNS.stream()
                .anyMatch(pattern -> pattern.matcher(message).find())
        ) {
            player.sendMessage(ColorUtils.color(MLPMessages.MESSAGE_FILTERED.getValue()));
            return;
        }

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (message.contains("[item]") && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_ITEM_IN_HAND_CHAT.getValue()));
            return;
        }

        if (!player.hasPermission("mlp.chat.bypass")
                && !this.cooldownManager.addAndHandleActionCooldown(player, "chat-message", this.cooldown)
        ) return;

        final Component messageComponent = this.getItemHover(itemStack, message);

        final Component format = ColorUtils.color(ChatConfig.CHAT_FORMAT.getValue(),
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
        if (ChatConfig.REGEX_PATTERNS.stream()
                .anyMatch(pattern -> pattern.matcher(message).find())
        ) {
            player.sendMessage(ColorUtils.color(MLPMessages.MESSAGE_FILTERED.getValue()));
            return;
        }

        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (message.contains("[item]") && itemStack.getType().isAir()) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_ITEM_IN_HAND_CHAT.getValue()));
            return;
        }

        final String currentServer = INSTANCE.getServerId();
        final Player remotePlayer = Bukkit.getPlayer(targetId);
        final String targetServer = remotePlayer == null ?
                this.playerManager.getServerByPlayerId(targetId) :
                currentServer;
        if (targetServer == null) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_OFFLINE.getValue()));
            return;
        }

        final Component messageComponent = this.getItemHover(itemStack, message);

        final Component format = ColorUtils.color(
                ChatConfig.MSG_SOURCE_FORMAT.getValue(),
                Placeholder.component("message", messageComponent),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("server", INSTANCE.getServerId()),
                Placeholder.parsed("target", targetName),
                Placeholder.parsed("target_server", targetServer),
                this.papiTag(player)
        );

        player.sendMessage(format);

        final RemotePlayerPrivateMessageEvent event = new RemotePlayerPrivateMessageEvent(
                player.getUniqueId(),
                targetId,
                MiniMessage.miniMessage().serialize(messageComponent)
        );

        if (targetServer.equals(currentServer))
            INSTANCE.getLocalEventBus().post(event);
        else
            INSTANCE.getRemoteEventBus().postToServer(event, targetServer);
    }

    public void receiveMessage(@NotNull RemotePlayerPrivateMessageEvent event) {
        final String message = event.getMessage();
        final Player player = Bukkit.getPlayer(event.getTargetId());
        if (player == null) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer.getBlockedPlayers().contains(event.getSourceId())) return;

        final Component format = ColorUtils.color(
                ChatConfig.MSG_TARGET_FORMAT.getValue(),
                Placeholder.component("message", MiniMessage.miniMessage().deserialize(message)),
                Placeholder.parsed("source_player", this.playerManager.getPlayerNameById(event.getSourceId())),
                Placeholder.parsed("source_server", event.getInstanceId()),
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("player_server", INSTANCE.getServerId()),
                this.papiTag(player)
        );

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

