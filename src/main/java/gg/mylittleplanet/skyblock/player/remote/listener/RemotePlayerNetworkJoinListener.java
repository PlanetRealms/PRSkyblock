package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.PlayerNetworkJoinEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkJoinEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static org.bukkit.event.EventPriority.HIGH;

@MLPListener
@MLPRemoteListener(RemotePlayerNetworkJoinEvent.class)
public class RemotePlayerNetworkJoinListener implements EventSubscriber<RemotePlayerNetworkJoinEvent>, Listener {

    @Override
    public void onEvent(@NotNull RemotePlayerNetworkJoinEvent event) {
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        notifyPlanetMembers(playerId, playerName, event.getMemberPlanet());
    }

    @EventHandler(ignoreCancelled = true, priority = HIGH)
    private void onPlanetLoad(PlayerNetworkJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        notifyPlanetMembers(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getMemberPlanet()
        );
    }

    public static void notifyPlanetMembers(@NotNull UUID playerId, @NotNull String playerName, @Nullable UUID memberPlanet) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final List<UUID> involvingPlanets = new ArrayList<>();
        involvingPlanets.add(playerId);
        if (memberPlanet != null)
            involvingPlanets.add(memberPlanet);

        // had concurrency issues, so copying to a new list first
        List.copyOf(Bukkit.getOnlinePlayers()).stream()
                .filter(member -> !member.getUniqueId().equals(playerId))
                .filter(player -> involvingPlanets.contains(playerManager.getPlanetIdForPlayer(player.getUniqueId())))
                .forEach(memberPlayer -> {
                    memberPlayer.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PLAYER_NETWORK_JOIN.get(),
                            Placeholder.parsed("player", playerName)
                    ));
                    sounds.get("planet-player-network-join").play(memberPlayer);
                });
    }
}
