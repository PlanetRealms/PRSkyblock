package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.MLPToolkit;
import gg.mylittleplanet.toolkit.actionbar.ActionBarManager;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@MLPListener
public class PlanetPlayerVisitorActionBarListener implements Listener {
    private final ActionBarManager actionBarManager = MLPToolkit.INSTANCE.getActionBarManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onPlayerPlanetJoin(PlayerPlanetJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final PlanetInstance planetInstance = event.getPlanetInstance();
        final PlanetData planetData = planetInstance.getPlanetData();

        // don't send action bar to planet members
        if (planetData.getMembersUUIDs(true).contains(player.getPlayerId()))
            return;

        final World world = planetInstance.getWorldInstance().getBukkitWorld();
        final String ownerName = playerManager.getPlayerNameByIdSafe(planetInstance.getPlanetId());

        actionBarManager.sendActionBar(
                player.getOnlinePlayer(),
                10,
                p -> {
                    final PlanetPVPMode pvpMode = ((PlanetPVPMode) planetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue()
                    );

                    // FIXME send msg to visitor on pvp mode change!
                    // FIXME make configurable
                    return switch (pvpMode) {
                        case DISABLED -> ColorUtils.color("<green>You are visiting " + ownerName);
                        case MEMBERS_ONLY -> ColorUtils.color("<green>You are visiting " + ownerName);
                        case EVERYONE ->
                                ColorUtils.color("<green>You are visiting " + ownerName + " <red>(PvP Enabled)");
                    };
                },
                p -> p.getWorld().equals(world)
        );
    }
}
