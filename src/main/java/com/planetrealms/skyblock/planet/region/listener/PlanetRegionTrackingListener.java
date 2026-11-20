package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress.Entry;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Bossbar presentation for persistent, per-player objective selections.
 * Selections are intentionally independent of this renderer so they can later
 * be consumed by BetterHUD without a data migration.
 */
@PRListener
public final class PlanetRegionTrackingListener implements Listener {
    private static final Map<UUID, Map<String, BossBar>> BARS = new HashMap<>();

    public PlanetRegionTrackingListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE,
                20L,
                20L,
                _ -> {
                    for (final Player player : Bukkit.getOnlinePlayers()) refresh(player);
                }
        ));
    }

    public static String key(UUID planetId, String regionId, Entry entry) {
        return planetId + ":" + PlanetRegionProgress.challengeKey(regionId, entry);
    }

    /**
     * A permission-based cap with one free slot, and progressively higher
     * tiers such as pr.skyblock.regions.track.3 / .5.
     */
    public static int limit(Player player) {
        int limit = 1;
        for (int i = 2; i <= 10; i++)
            if (player.hasPermission("pr.skyblock.regions.track." + i))
                limit = i;
        return limit;
    }

    public static boolean toggle(Player player, PRPlayer prPlayer, String regionId, Entry entry) {
        final var data = planetData(player);
        if (data == null || !data.getUnlockedRegions().contains(regionId)
                || !data.getPlanetConfig().regionsConfig().getRegions().containsKey(regionId))
            return false;
        final String key = key(data.getPlanetId(), regionId, entry);
        final Set<String> current = prPlayer.getTrackedRegionRequirements();
        final long activeSelections = current.stream()
                .filter(selection -> selection.startsWith(data.getPlanetId() + ":"))
                .count();
        if (!current.contains(key) && activeSelections >= limit(player)) {
            player.sendMessage(ColorUtils.color(
                    "<red>You can track up to " + limit(player) + " region objective(s)."
            ));
            return false;
        }
        final boolean added = prPlayer.toggleTrackedRegionRequirement(key);
        player.sendMessage(ColorUtils.color(
                added
                        ? "<green>Now tracking this region objective."
                        : "<yellow>Stopped tracking this region objective."
        ));
        refresh(player);
        return true;
    }

    private static RemotePlanetData planetData(Player player) {
        final UUID id = player.getUniqueId();
        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(id);
        final var data = INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false);
        return data != null && data.isMember(id, true) ? data : null;
    }

    private static void refresh(Player player) {
        final UUID id = player.getUniqueId();
        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(id);
        final RemotePlanetData data = planetData(player);
        final Map<String, BossBar> bars = BARS.computeIfAbsent(id, _ -> new HashMap<>());

        if (prPlayer == null || data == null) {
            clear(player);
            return;
        }

        final var regions = data.getPlanetConfig().regionsConfig().getRegions();
        final List<String> keys = new ArrayList<>(prPlayer.getTrackedRegionRequirements());
        // Stable ordering across restarts, and permission changes immediately
        // reduce the number of visible bars without deleting saved selections.
        keys.sort(String::compareTo);
        final Set<String> shown = new HashSet<>();
        for (final String key : keys) {
            if (shown.size() >= limit(player)) break;
            final String prefix = data.getPlanetId() + ":";
            if (!key.startsWith(prefix)) continue;
            final int separator = key.indexOf(':', prefix.length());
            if (separator <= 0) continue;
            final String regionId = key.substring(prefix.length(), separator);
            final var region = regions.get(regionId);
            if (region == null || !data.getUnlockedRegions().contains(regionId)) continue;

            Entry selected = null;
            for (final Entry entry : PlanetRegionProgress.entries(region)) {
                if (key.equals(key(data.getPlanetId(), regionId, entry))) {
                    selected = entry;
                    break;
                }
            }
            if (selected == null) continue;

            final var context = new com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext(data);
            final float progress = Math.clamp(PlanetRegionProgress.progress(regionId, selected, data, context), 0f, 1f);
            final String period = switch (selected.period()) {
                case ONCE -> "Main";
                case DAILY -> "Daily";
                case WEEKLY -> "Weekly";
            };
            final int displayIndex = selected.index() + 1;
            final double target = PlanetRegionProgress.targetValue(selected);
            final String amount = target > 0
                    ? (PlanetRegionProgress.isIncremental(selected)
                            ? Long.toString((long) PlanetRegionProgress.earnedInPeriod(regionId, selected, data, context))
                            : selected.requirement().requirement().getCurrentValueString(context))
                            + "/" + (long) target
                    : "";
            final String title = ColorUtils.toColoredLegacy(
                    "<aqua>" + net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
                            .serialize(region.displayName())
                            + " <gray>• " + period + " #" + displayIndex
                            + (amount.isEmpty() ? "" : " <white>" + amount)
                            + " <yellow>" + Math.round(progress * 100f) + "%"
            );
            final BossBar bar = bars.computeIfAbsent(
                    key,
                    _ -> {
                        final BossBar created = Bukkit.createBossBar("", BarColor.BLUE, BarStyle.SOLID);
                        created.addPlayer(player);
                        created.setVisible(true);
                        return created;
                    }
            );
            bar.setTitle(title);
            bar.setProgress(progress);
            bar.setColor(progress >= 1f ? BarColor.GREEN : BarColor.BLUE);
            shown.add(key);
        }

        for (final String key : new ArrayList<>(bars.keySet())) {
            if (shown.contains(key)) continue;
            final BossBar bar = bars.remove(key);
            bar.removeAll();
        }
        if (bars.isEmpty()) BARS.remove(id);
    }

    private static void clear(Player player) {
        final Map<String, BossBar> bars = BARS.remove(player.getUniqueId());
        if (bars != null) bars.values().forEach(BossBar::removeAll);
    }

    @EventHandler
    public void onJoin(PRPlayerJoinEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (player != null) refresh(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clear(event.getPlayer());
    }
}
