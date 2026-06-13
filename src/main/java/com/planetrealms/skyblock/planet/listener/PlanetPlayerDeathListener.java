package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetDeathEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetPlayerDeathListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onPlayerDeath(PlayerDeathEvent event) {
        final Player player = event.getEntity();
        final var playerId = player.getUniqueId();
        final PRPlayer PRPlayer = playerManager.getFromCache(playerId);
        if (PRPlayer == null) return;

        final var worldName = player.getWorld().getName();

        if (!planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;
        final var planetInstance = planetManager.getInstanceFromWorld(worldName);
        if (planetInstance == null) return;

        new PlayerPlanetDeathEvent(planetInstance, PRPlayer).callEvent();
    }
}
