package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkQuitEvent;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerNetworkQuitEvent.class)
public class RemotePlayerNetworkQuitListener implements EventSubscriber<RemotePlayerNetworkQuitEvent> {

    @Override
    public void onEvent(@NotNull RemotePlayerNetworkQuitEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        notifyPlanetMembers(playerId, playerName, event.getMemberPlanet());
    }

    public static void notifyPlanetMembers(@NotNull UUID playerId, @NotNull String playerName, @Nullable UUID memberPlanet) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final List<UUID> involvingPlanets = new ArrayList<>();
        involvingPlanets.add(playerId);
        if (memberPlanet != null)
            involvingPlanets.add(memberPlanet);

        Bukkit.getOnlinePlayers().stream()
                .filter(member -> !member.getUniqueId().equals(playerId))
                .filter(player -> involvingPlanets.contains(playerManager.getPlanetIdForPlayer(player.getUniqueId())))
                .forEach(memberPlayer -> {
                    memberPlayer.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PLAYER_NETWORK_QUIT.getValue(),
                            Placeholder.parsed("player", playerName)
                    ));
                    sounds.get("planet-player-network-quit").play(memberPlayer);
                });
    }
}
