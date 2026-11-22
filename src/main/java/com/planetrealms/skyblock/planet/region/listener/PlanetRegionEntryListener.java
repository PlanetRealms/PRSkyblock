package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.actionbar.ActionBar;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@PRListener
@NotNullByDefault
public final class PlanetRegionEntryListener implements Listener {

    @EventHandler
    public void onRegionEnter(PlanetPlayerRegionEnterEvent event) {
        final @Nullable Player player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;

        final var region = event.getRegion();
        final var planet = event.getPlanetInstance();
        PRToolkit.INSTANCE.getActionBarManager().addActionBar(
                player,
                ActionBar.builder()
                        .priority(10)
                        .durationTicks(60)
                        .text(ColorUtils.color(
                                "<gray>Entering <region>",
                                Placeholder.component("region", region.displayName())
                        ))
                        .condition(p -> {
                            if (!planet.getWorldInstance().getBukkitWorld().equals(p.getWorld()))
                                return false;
                            final var current = planet.getPlanetData().getPlanetConfig().regionsConfig()
                                    .regionAt(p.getLocation().getBlockX(), p.getLocation().getBlockZ());
                            return current != null && current.id().equals(region.id());
                        })
                        .build()
        );
    }
}
