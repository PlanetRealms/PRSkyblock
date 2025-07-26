package gg.mylittleplanet.skyblock.player.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerNetworkJoinEvent;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlayerNetworkJoinEvent.class)
public class RemotePlayerNetworkJoinListener implements EventSubscriber<RemotePlayerNetworkJoinEvent> {

    @Override
    public void onEvent(@NotNull RemotePlayerNetworkJoinEvent event) {
        System.out.println("NETWORK JOIN EVENT RECEIVED");
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();

        notifyPlanetMembers(playerId, playerName, event.getMemberPlanets());
    }

    public static void notifyPlanetMembers(@NotNull UUID playerId, @NotNull String playerName, @NotNull List<UUID> memberPlanets) {
        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final List<UUID> involvingPlanets = new ArrayList<>(memberPlanets);
        involvingPlanets.add(playerId);

        Bukkit.getOnlinePlayers().stream()
                .map(Player::getUniqueId)
                .filter(memberId -> !memberId.equals(playerId))
                .map(playerManager::get)
                .filter(player -> involvingPlanets.contains(planetManager.getPlanetIdForPlayer(player)))
                .forEach(member -> {
                    final Player memberPlayer = member.getOnlinePlayer();
                    assert memberPlayer != null;

                    memberPlayer.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_PLAYER_NETWORK_JOIN.getValue(),
                            Placeholder.parsed("player", playerName)
                    ));
                    sounds.get("planet-player-network-join").play(memberPlayer);
                });
    }
}
