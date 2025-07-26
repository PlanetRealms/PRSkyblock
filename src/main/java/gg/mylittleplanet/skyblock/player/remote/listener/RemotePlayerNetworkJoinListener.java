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
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @Override
    public void onEvent(@NotNull RemotePlayerNetworkJoinEvent event) {
        System.out.println("NETWORK JOIN EVENT RECEIVED");
        final UUID playerId = event.getPlayerId();
        final String playerName = event.getPlayerName();
        final List<UUID> involvingPlanets = new ArrayList<>(event.getMemberPlanets());
        involvingPlanets.add(playerId);

        // FIXME can the same be done but for quit event?
        // send message to all online members of the planets the player is a member of
        // that the player has joined the network
        Bukkit.getOnlinePlayers().stream()
                .map(Player::getUniqueId)
                .filter(memberId -> !memberId.equals(playerId))
                .map(playerManager::get)
                .peek(player -> {
                    System.out.println("ONLINE PLAYER: " + player.getPlayerName());
                    System.out.println("PLAYER PLANET ID: " + planetManager.getPlanetIdForPlayer(player));
                    System.out.println("INVOLVING PLANETS: " + involvingPlanets);
                })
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
