package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.chat.config.ChatConfig;
import gg.mylittleplanet.skyblock.player.event.chat.MLPPlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.player.event.chat.MLPPlayerChatPreProcessEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerChatListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @EventHandler
    public void onChat(MLPPlayerChatPreProcessEvent event) {
        final UUID playerId = event.getPlayer().getPlayerId();
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(playerId);

        if (!mlpPlayer.isTeamChatEnabled()) return;

        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData planetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) {
            mlpPlayer.setTeamChatEnabled(false);
            return;
        }

        event.getAllowedViewers().addAll(planetData.getMembersUUIDs(true));
        event.setFormat(ChatConfig.PLANET_CHAT_FORMAT.get());
        event.setLogPrefix("[Planet Chat] ");
    }

    @EventHandler
    public void onChatSpy(MLPPlayerChatMessageSendEvent event) {
        final Set<UUID> allowedViewers = event.getAllowedViewers();
        if (allowedViewers.isEmpty()) return;

        final Component spyFormat = ColorUtils.color(
                ChatConfig.PLANET_CHAT_SPY_PREFIX.get(),
                Placeholder.component("message", event.getMessage())
        );

        this.playerManager.getValues().stream()
                .filter(mlpPlayer -> !allowedViewers.contains(mlpPlayer.getPlayerId()))
                .filter(chatPlayer -> chatPlayer.isSpying(event.getSender()))
                .forEach(mlpPlayer -> {
                    final Player player = mlpPlayer.getOnlinePlayer();
                    if (player != null)
                        player.sendMessage(spyFormat);
                });
    }
}
