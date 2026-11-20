package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionLeaveEvent;
import com.planetrealms.skyblock.planet.region.hud.PlanetRegionHudState;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.actionbar.ActionBar;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Announces region entry through BetterHud's PAPI text and PRToolkit actionbars.
 * No region-entry task or Bukkit bossbar is required.
 */
@PRListener
public final class PlanetRegionEntryListener implements Listener {
    private static final long RAPID_CROSSING_COOLDOWN_MILLIS = 1_500L;
    private final Map<UUID, Long> lastEntryByPlayer = new HashMap<>();

    @EventHandler
    public void onRegionEnter(PlanetPlayerRegionEnterEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Player player = prPlayer.getOnlinePlayer();
        if (player == null) return;

        final UUID playerId = player.getUniqueId();
        final long now = System.currentTimeMillis();
        final Long previous = lastEntryByPlayer.put(playerId, now);
        PlanetRegionHudState.clearEntry(playerId);
        if (previous != null && now - previous < RAPID_CROSSING_COOLDOWN_MILLIS) return;

        final PlanetInstance planet = event.getPlanetInstance();
        final PlanetRegionConfig region = event.getRegion();
        final var data = planet.getPlanetData();
        final boolean member = data.isMember(playerId, true);
        final float progress = member
                ? PlanetRegionProgress.totalProgress(region, RemotePlanetData.of(data))
                : 1f;
        final boolean completed = member && data.getRewardedRegions().contains(region.id());
        final String name = PlainTextComponentSerializer.plainText().serialize(region.displayName());
        final String text = "Entering " + name
                + (member ? completed ? " - Completed" : " - " + Math.round(progress * 100f) + "%" : "");

        PlanetRegionHudState.showEntry(playerId, planet.getPlanetId(), region.id(), text);

        final String description = region.entryDescription();
        if (!member || description.isBlank()) return;
        if (region.entryDescriptionFirstVisitOnly()
                && !prPlayer.markRegionIntroductionSeen(planet.getPlanetId(), region.id()))
            return;

        final ActionBar bar = ActionBar.builder()
                .priority(10)
                .durationTicks(120)
                .text(ColorUtils.color(
                        description,
                        Placeholder.component("region", region.displayName())
                ))
                .condition(p -> PlanetRegionHudState.isEntryActive(
                        p.getUniqueId(), planet.getPlanetId(), region.id()
                ))
                .build();
        PRToolkit.INSTANCE.getActionBarManager().addActionBar(player, bar);
    }

    @EventHandler
    public void onRegionLeave(PlanetPlayerRegionLeaveEvent event) {
        PlanetRegionHudState.clearEntry(event.getPlayer().getPlayerId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        final UUID id = event.getPlayer().getUniqueId();
        lastEntryByPlayer.remove(id);
        PlanetRegionHudState.clearEntry(id);
    }
}
