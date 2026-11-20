package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionLeaveEvent;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import lombok.AllArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Shows the temporary region bossbar and configured entry description.
 */
@PRListener
public final class PlanetRegionEntryListener implements Listener {
    private static final long DISPLAY_MILLIS = 6_000L;
    private static final long RAPID_CROSSING_COOLDOWN_MILLIS = 1_500L;

    private final Map<UUID, EntryDisplay> displaysByPlayer = new HashMap<>();

    public PlanetRegionEntryListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE,
                10L,
                10L,
                _ -> {
                    final long now = System.currentTimeMillis();
                    this.displaysByPlayer.values().removeIf(
                            display -> {
                                if (now - display.shownAt < DISPLAY_MILLIS) return false;
                                display.hide();
                                return true;
                            }
                    );
                }
        ));
    }

    @EventHandler
    public void onRegionEnter(PlanetPlayerRegionEnterEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();
        final long now = System.currentTimeMillis();
        final EntryDisplay previous = this.displaysByPlayer.get(playerId);
        if (previous != null) {
            previous.hide();
            if (now - previous.shownAt < RAPID_CROSSING_COOLDOWN_MILLIS) return;
        }

        final PlanetInstance planet = event.getPlanetInstance();
        final PlanetRegionConfig region = event.getRegion();
        final var data = planet.getPlanetData();
        final boolean member = data.isMember(playerId, true);
        final float progress = member
                ? PlanetRegionProgress.totalProgress(region, RemotePlanetData.of(data))
                : 1f;
        final boolean complete = member && data.getRewardedRegions().contains(region.id());
        final String name = PlainTextComponentSerializer.plainText().serialize(region.displayName());
        final String title = ColorUtils.toColoredLegacy(
                "<gold>Entering <white>" + name
                        + (member
                                ? complete
                                        ? " <green>• Completed"
                                        : " <yellow>• " + Math.round(progress * 100f) + "%"
                                : "")
        );

        final BossBar bar = Bukkit.createBossBar(
                title,
                complete ? BarColor.GREEN : member ? BarColor.YELLOW : BarColor.WHITE,
                BarStyle.SOLID
        );
        bar.setProgress(Math.clamp(progress, 0f, 1f));
        bar.addPlayer(player);
        bar.setVisible(true);
        this.displaysByPlayer.put(playerId, new EntryDisplay(now, bar));

        final String description = region.entryDescription();
        // Visitors see only the region name; progression guidance belongs to members.
        if (!member || description.isBlank()) return;

        if (region.entryDescriptionFirstVisitOnly()) {
            final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);
            if (prPlayer == null || !prPlayer.markRegionIntroductionSeen(planet.getPlanetId(), region.id()))
                return;
        }

        player.sendActionBar(ColorUtils.color(
                description,
                Placeholder.component("region", region.displayName())
        ));
    }

    @EventHandler
    public void onRegionLeave(PlanetPlayerRegionLeaveEvent event) {
        // Direct transitions keep the cooldown. The next entry replaces the bar.
        if (event.isEnteringAnotherRegion()) return;
        final EntryDisplay display = this.displaysByPlayer.remove(event.getPlayer().getPlayerId());
        if (display != null)
            display.hide();
    }

    @AllArgsConstructor
    private static final class EntryDisplay {
        private final long shownAt;
        private @Nullable BossBar bar;

        private void hide() {
            if (this.bar == null) return;
            this.bar.removeAll();
            this.bar = null;
        }
    }
}
