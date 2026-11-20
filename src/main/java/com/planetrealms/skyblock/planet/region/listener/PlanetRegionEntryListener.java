package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Short-lived region-entry display. The region state and config are shared with
 * the inventory UI, making a BetterHUD renderer possible without data changes.
 * Location checks only occur on horizontal block changes and teleports.
 */
@PRListener
public final class PlanetRegionEntryListener implements Listener {
    private static final long DISPLAY_MILLIS = 6_000L;
    private static final long RAPID_CROSSING_COOLDOWN_MILLIS = 1_500L;

    private final Map<UUID, Presence> presenceByPlayer = new HashMap<>();

    public PlanetRegionEntryListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE,
                10L,
                10L,
                _ -> {
                    final long now = System.currentTimeMillis();
                    for (final Presence state : presenceByPlayer.values()) {
                        if (state.bar == null || now < state.expiresAt) continue;
                        state.bar.removeAll();
                        state.bar = null;
                    }
                }
        ));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent) return;
        final Location from = event.getFrom();
        final Location to = event.getTo();
        if (to == null || (from.getWorld().equals(to.getWorld())
                && from.getBlockX() == to.getBlockX()
                && from.getBlockZ() == to.getBlockZ()))
            return;
        this.update(event.getPlayer(), to);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        final Location target = event.getTo();
        if (target != null)
            this.update(event.getPlayer(), target);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        // The planet join handler may teleport asynchronously after login.
        final UUID id = event.getPlayer().getUniqueId();
        INSTANCE.getTaskScheduler().schedule(Tasks.later(
                INSTANCE,
                40L,
                _ -> {
                    final Player player = Bukkit.getPlayer(id);
                    if (player != null && player.isOnline()) this.update(player, player.getLocation());
                }
        ));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        final UUID id = event.getPlayer().getUniqueId();
        INSTANCE.getTaskScheduler().schedule(Tasks.later(
                INSTANCE,
                1L,
                _ -> {
                    final Player player = Bukkit.getPlayer(id);
                    if (player != null && player.isOnline()) this.update(player, player.getLocation());
                }
        ));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.clear(event.getPlayer().getUniqueId());
    }

    private void update(Player player, Location at) {
        final UUID playerId = player.getUniqueId();
        if (at.getWorld() == null) {
            this.clear(playerId);
            return;
        }
        final PlanetInstance planet = INSTANCE.getPlanetManager().getInstanceFromWorld(at.getWorld().getName());
        if (planet == null || !planet.getWorldInstance().getBukkitWorld().equals(at.getWorld())) {
            this.clear(playerId);
            return;
        }

        final var data = planet.getPlanetData();
        final PlanetRegionConfig region = data.getPlanetConfig().regionsConfig()
                .regionAt(at.getBlockX(), at.getBlockZ());
        if (region == null || !data.getUnlockedRegions().contains(region.id())) {
            this.clear(playerId);
            return;
        }

        final UUID planetId = planet.getPlanetId();
        final Presence previous = this.presenceByPlayer.get(playerId);
        if (previous != null && previous.planetId.equals(planetId)
                && previous.regionId.equals(region.id()))
            return;

        // Remove the old bar even if the next notification is suppressed.
        final long now = System.currentTimeMillis();
        final long lastShown = previous == null ? 0L : previous.lastShown;
        this.clear(playerId);
        final Presence state = new Presence(planetId, region.id(), lastShown);
        this.presenceByPlayer.put(playerId, state);
        if (now - lastShown < RAPID_CROSSING_COOLDOWN_MILLIS) return;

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
        state.bar = bar;
        state.expiresAt = now + DISPLAY_MILLIS;
        state.lastShown = now;

        final String description = region.entryDescription();
        // Visitors see only the region name; progression guidance belongs to members.
        if (!member || description.isBlank()) return;

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);
        if (region.entryDescriptionFirstVisitOnly()) {
            if (prPlayer == null || !prPlayer.markRegionIntroductionSeen(planetId, region.id()))
                return;
        }

        player.sendActionBar(ColorUtils.color(
                description,
                Placeholder.component("region", region.displayName())
        ));
    }

    private void clear(UUID playerId) {
        final Presence previous = presenceByPlayer.remove(playerId);
        if (previous != null && previous.bar != null)
            previous.bar.removeAll();
    }

    private static final class Presence {
        private final UUID planetId;
        private final String regionId;
        private long lastShown;
        private long expiresAt;
        private @Nullable BossBar bar;

        private Presence(UUID planetId, String regionId, long lastShown) {
            this.planetId = planetId;
            this.regionId = regionId;
            this.lastShown = lastShown;
        }
    }
}
