package gg.mylittleplanet.skyblock.planet.leaderboard.hologram;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.holoeasy.hologram.Hologram;

@MLPListener
public class PlanetLeaderboardHologramListener implements Listener {

    private final PlanetLeaderboardHologramManager hologramManager = MLPSkyblock.INSTANCE.getPlanetLeaderboardHologramManager();

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        for (Hologram hologram : this.hologramManager.getValues())
            hologram.show(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        for (Hologram hologram : this.hologramManager.getValues())
            hologram.hide(event.getPlayer());
    }
}
