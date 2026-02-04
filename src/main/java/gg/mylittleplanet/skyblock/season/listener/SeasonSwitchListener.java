package gg.mylittleplanet.skyblock.season.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

@MLPListener
public class SeasonSwitchListener implements Listener {

    private final GlobalSeasonManager seasonManager = MLPSkyblock.INSTANCE.getGlobalSeasonManager();

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onJoin(AsyncPlayerPreLoginEvent event) {
        if (this.seasonManager.isSwitchingSeasons())
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    ColorUtils.color(MLPMessages.SEASON_END_KICK.get())
            );
    }
}
