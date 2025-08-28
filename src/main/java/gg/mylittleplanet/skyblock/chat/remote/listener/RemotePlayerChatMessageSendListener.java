package gg.mylittleplanet.skyblock.chat.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlayerChatMessageSendEvent.class)
public class RemotePlayerChatMessageSendListener implements EventSubscriber<RemotePlayerChatMessageSendEvent> {

    @Override
    public void onEvent(@NotNull RemotePlayerChatMessageSendEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
                if (mlpPlayer == null) continue;

                if (mlpPlayer.getBlockedPlayers().contains(event.getSourcePlayerId())) continue;

                player.sendMessage(MiniMessage.miniMessage().deserialize(event.getMessage()));
            }
        }));
    }
}
