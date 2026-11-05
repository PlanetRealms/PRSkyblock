package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.actionbar.ActionBar;
import com.planetrealms.toolkit.actionbar.ActionBarManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@PRListener
public class PlanetPlayerVisitorActionBarListener implements Listener {
    private final ActionBarManager actionBarManager = PRToolkit.INSTANCE.getActionBarManager();
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onPlayerPlanetJoin(PlayerPlanetEnterEvent event) {
        // Re-entering the same world must not register another visitor action bar.
        if (event.isAlreadyOnThePlanet()) return;

        final PRPlayer player = event.getPlayer();
        final var bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        final PlanetData planetData = planetInstance.getPlanetData();
        // don't send action bar to planet members
        if (planetData.isMember(player.getPlayerId(), true))
            return;

        final World world = planetInstance.getWorldInstance().getBukkitWorld();
        final String ownerName = playerManager.getPlayerNameByIdSafe(planetInstance.getPlanetId());

        actionBarManager.addActionBar(
                player.getOnlinePlayer(),
                ActionBar.builder()
                        .condition(p -> p.getWorld().equals(world))
                        .textProvider(_ -> {
                            final PlanetPVPMode pvpMode = ((PlanetPVPMode) planetData.getSettings().getSetting(PlanetSettingImpl.PVP).getValue());

                            final TagResolver.Single placeholder = Placeholder.parsed("planet_owner", ownerName);
                            return switch (pvpMode) {
                                case DISABLED -> ColorUtils.color(
                                        PRMessages.PLANET_PVP_MODE_DISABLED_ACTIONBAR.get(),
                                        placeholder
                                );
                                case MEMBERS_ONLY -> ColorUtils.color(
                                        PRMessages.PLANET_PVP_MODE_MEMBERS_ONLY_ACTIONBAR.get(),
                                        placeholder
                                );
                                case EVERYONE -> ColorUtils.color(
                                        PRMessages.PLANET_PVP_MODE_EVERYONE_ACTIONBAR.get(),
                                        placeholder
                                );
                            };
                        })
                        .build()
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
//                    p.sendMessage(ColorUtils.color(PRMessages.PLANET_PVP_JUST_ENABLED.get()));
//                    sounds.get("planet-pvp-just-enabled").play(p);
//                });
//    }
}
