package com.planetrealms.skyblock.season.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

@PRListener
public class SeasonSwitchListener implements Listener {

    private final GlobalSeasonManager seasonManager = PRSkyblock.INSTANCE.getGlobalSeasonManager();

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onJoin(AsyncPlayerPreLoginEvent event) {
        if (this.seasonManager.isSwitchingSeasons())
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    ColorUtils.color(PRMessages.SEASON_END_KICK.get())
            );
    }
}
