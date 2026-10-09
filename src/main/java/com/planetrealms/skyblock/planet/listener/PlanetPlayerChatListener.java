package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import com.planetrealms.skyblock.player.event.chat.PRPlayerChatMessageSendEvent;
import com.planetrealms.skyblock.player.event.chat.PRPlayerChatPreProcessEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetPlayerChatListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @EventHandler
    public void onChat(PRPlayerChatPreProcessEvent event) {
        final UUID playerId = event.getPlayer().getPlayerId();
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);

        if (!prPlayer.isTeamChatEnabled()) return;

        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final RemotePlanetData planetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) {
            prPlayer.setTeamChatEnabled(false);
            return;
        }

        event.getAllowedViewers().addAll(planetData.getMembersUUIDs(true));
        event.setFormat(ChatConfig.PLANET_CHAT_FORMAT.get());
        event.setLogPrefix("[Planet Chat] ");
    }

    @EventHandler
    public void onChatSpy(PRPlayerChatMessageSendEvent event) {
        final Set<UUID> allowedViewers = event.getAllowedViewers();
        if (allowedViewers.isEmpty()) return;

        final Component spyFormat = ColorUtils.color(
                ChatConfig.PLANET_CHAT_SPY_PREFIX.get(),
                Placeholder.component("message", event.getMessage())
        );

        // Iterate over online Bukkit players directly to avoid O(cached_players) scan over offline PRPlayer cache
        for (Player player : org.bukkit.Bukkit.getOnlinePlayers()) {
            final UUID uuid = player.getUniqueId();
            if (allowedViewers.contains(uuid)) continue;

            final PRPlayer prPlayer = this.playerManager.getFromCache(uuid);
            if (prPlayer == null) continue;

            if (prPlayer.isSpying(event.getSender()))
                player.sendMessage(spyFormat);
        }
    }
}
