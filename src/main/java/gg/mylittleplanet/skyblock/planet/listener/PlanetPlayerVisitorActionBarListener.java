package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetJoinEvent;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.MLPToolkit;
import gg.mylittleplanet.toolkit.actionbar.ActionBarManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@MLPListener
public class PlanetPlayerVisitorActionBarListener implements Listener {
    private final ActionBarManager actionBarManager = MLPToolkit.INSTANCE.getActionBarManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true)
    private void onPlayerPlanetJoin(PlayerPlanetJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final PlanetInstance planetInstance = event.getPlanetInstance();

        final PlanetData planetData = planetInstance.getPlanetData();
        System.out.println("ADD TO WORLD VISITORS " + player.getPlayerName() + " TO PLANET " + planetInstance.getPlanetId());
        planetData.addPlayerToWorld(player.getPlayerId());

        // don't send action bar to planet members
        if (planetData.getMembersUUIDs(true).contains(player.getPlayerId()))
            return;

        final World world = planetInstance.getWorldInstance().getBukkitWorld();
        final String ownerName = playerManager.getPlayerNameByIdSafe(planetInstance.getPlanetId());

        actionBarManager.sendActionBar(
                player.getOnlinePlayer(),
                10,
                p -> {
                    final PlanetPVPMode pvpMode = ((PlanetPVPMode) planetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue());

                    final TagResolver.Single placeholder = Placeholder.parsed("planet_owner", ownerName);
                    return switch (pvpMode) {
                        case DISABLED -> ColorUtils.color(
                                MLPMessages.PLANET_PVP_MODE_DISABLED_ACTIONBAR.get(),
                                placeholder
                        );
                        case MEMBERS_ONLY -> ColorUtils.color(
                                MLPMessages.PLANET_PVP_MODE_MEMBERS_ONLY_ACTIONBAR.get(),
                                placeholder
                        );
                        case EVERYONE -> ColorUtils.color(
                                MLPMessages.PLANET_PVP_MODE_EVERYONE_ACTIONBAR.get(),
                                placeholder
                        );
                    };
                },
                p -> p.getWorld().equals(world),
                false
        );
    }


    // NO LONGER NEEDED BECAUSE NOW WE DON'T ALLOW TO CHANGE THE PVP MODE WITH VISITORS ON THE PLANET WORLD
//    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
//    private void onSettingChange(PlanetSettingChangeEvent event) {
//        final PlanetInstance planetInstance = event.getPlanetInstance();
//        final PlanetData planetData = planetInstance.getPlanetData();
//        final PlanetSettingImpl settingImpl = event.getSettingImpl();
//        if (settingImpl != PlanetSettingImpl.PVP) return;
//
//        final var setting = planetData.getSettings().getSetting(settingImpl);
//        final PlanetPVPMode pvpMode = (PlanetPVPMode) setting.getValue();
//        if (pvpMode != PlanetPVPMode.EVERYONE) return;
//
//        // get non planet members on the planet world
//        final var world = planetInstance.getWorldInstance().getBukkitWorld();
//        final Set<UUID> memberUUIDs = planetData.getMembersUUIDs(true);
//        world.getPlayers().stream()
//                .filter(p -> !memberUUIDs.contains(p.getUniqueId()))
//                .forEach(p -> {
//                    p.sendMessage(ColorUtils.color(MLPMessages.PLANET_PVP_JUST_ENABLED.get()));
//                    sounds.get("planet-pvp-just-enabled").play(p);
//                });
//    }
}
