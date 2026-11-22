package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.actionbar.ActionBar;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

/**
 * Shows the configured region introduction using the existing PRToolkit
 * actionbar. No separate HUD, player tracking state, or entry timer.
 */
@PRListener
public final class PlanetRegionEntryListener implements Listener {

    @EventHandler
    public void onRegionEnter(PlanetPlayerRegionEnterEvent event) {
        final var prPlayer = event.getPlayer();
        final var player = prPlayer.getOnlinePlayer();
        if (player == null) return;

        final var planet = event.getPlanetInstance();
        final var region = event.getRegion();
        final var data = planet.getPlanetData();
        final String description = region.entryDescription();
        if (!data.isMember(player.getUniqueId(), true) || description.isBlank()) return;
        if (region.entryDescriptionFirstVisitOnly()
                && !prPlayer.markRegionIntroductionSeen(planet.getPlanetId(), region.id()))
            return;

        final var world = planet.getWorldInstance().getBukkitWorld();
        final var regions = data.getPlanetConfig().regionsConfig();
        final ActionBar bar = ActionBar.builder()
                .priority(10)
                .durationTicks(120)
                .text(ColorUtils.color(
                        description,
                        Placeholder.component("region", region.displayName())
                ))
                .condition(p -> {
                    if (!world.equals(p.getWorld())) return false;
                    final var current = regions.regionAt(
                            p.getLocation().getBlockX(), p.getLocation().getBlockZ()
                    );
                    return current != null && current.id().equals(region.id());
                })
                .build();
        PRToolkit.INSTANCE.getActionBarManager().addActionBar(player, bar);
    }
}
