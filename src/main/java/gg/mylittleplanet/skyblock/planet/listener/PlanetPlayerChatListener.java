package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.chat.MLPChat;
import gg.mylittleplanet.chat.event.MLPChatMessageBroadcastEvent;
import gg.mylittleplanet.chat.event.MLPPlayerChatEvent;
import gg.mylittleplanet.chat.player.MLPChatPlayer;
import gg.mylittleplanet.chat.player.MLPChatPlayerManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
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
    private final MLPChatPlayerManager chatPlayerManager = MLPChat.INSTANCE.getPlayerManager();

    @EventHandler
    public void onChat(MLPPlayerChatEvent event) {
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
        event.setFormat(PlanetGlobalConfig.PlanetChat.PLANET_CHAT_FORMAT.get());
    }

    @EventHandler
    public void onChatSpy(MLPChatMessageBroadcastEvent event) {
        final Set<UUID> allowedViewers = event.getAllowedViewers();
        if (allowedViewers.isEmpty()) return;

        final Component spyFormat = ColorUtils.color(
                PlanetGlobalConfig.PlanetChat.PLANET_CHAT_SPY_PREFIX.get(),
                Placeholder.component("message", event.getMessage())
        );

        this.chatPlayerManager.getValues().stream()
                .filter(mlpPlayer -> !allowedViewers.contains(mlpPlayer.getPlayerId()))
                .filter(MLPChatPlayer::isSpying)
                .forEach(mlpPlayer -> {
                    final Player player = mlpPlayer.getOnlinePlayer();
                    if (player != null)
                        player.sendMessage(spyFormat);
                });
    }
}
