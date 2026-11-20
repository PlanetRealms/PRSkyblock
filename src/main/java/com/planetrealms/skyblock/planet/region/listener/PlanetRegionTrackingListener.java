package com.planetrealms.skyblock.planet.region.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress.Entry;
import com.planetrealms.skyblock.planet.region.hud.PlanetRegionHudState;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Maintains immutable tracked-objective text snapshots for BetterHud.
 * Player selections remain persisted in PRPlayer, independently of the renderer.
 */
@PRListener
public final class PlanetRegionTrackingListener implements Listener {

    public PlanetRegionTrackingListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(
                INSTANCE, 20L, 20L, _ -> {
                    for (final Player player : Bukkit.getOnlinePlayers())
                        refresh(player);
                }
        ));
    }

    public static String key(UUID planetId, String regionId, Entry entry) {
        return planetId + ":" + PlanetRegionProgress.challengeKey(regionId, entry);
    }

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
                added ? "<green>Now tracking this region objective."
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
        if (prPlayer == null || prPlayer.getTrackedRegionRequirements().isEmpty()) {
            PlanetRegionHudState.clearTracked(id);
            return;
        }

        final RemotePlanetData data = planetData(player);
        if (data == null) {
            PlanetRegionHudState.clearTracked(id);
            return;
        }

        final var regions = data.getPlanetConfig().regionsConfig().getRegions();
        final List<String> keys = new ArrayList<>(prPlayer.getTrackedRegionRequirements());
        keys.sort(String::compareTo);
        final List<String> lines = new ArrayList<>();
        final List<String> activeKeys = new ArrayList<>();
        final String prefix = data.getPlanetId() + ":";
        final var context = new RemotePlanetRequirementContext(data);
        final int visible = limit(player);

        for (final String key : keys) {
            if (lines.size() >= visible) break;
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

            final float progress = Math.clamp(
                    PlanetRegionProgress.progress(regionId, selected, data, context), 0f, 1f
            );
            final String period = switch (selected.period()) {
                case ONCE -> "Main";
                case DAILY -> "Daily";
                case WEEKLY -> "Weekly";
            };
            final double target = PlanetRegionProgress.targetValue(selected);
            final String amount = target > 0
                    ? (PlanetRegionProgress.isIncremental(selected)
                            ? Long.toString((long) PlanetRegionProgress.earnedInPeriod(regionId, selected, data, context))
                            : selected.requirement().requirement().getCurrentValueString(context))
                            + "/" + (long) target + " "
                    : "";
            final String name = PlainTextComponentSerializer.plainText().serialize(region.displayName());
            activeKeys.add(key);
            lines.add(name + " - " + period + " #" + (selected.index() + 1)
                    + " - " + amount + Math.round(progress * 100f) + "%");
        }
        PlanetRegionHudState.updateTracked(id, activeKeys, lines);
    }

    @EventHandler
    public void onJoin(PRPlayerJoinEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (player != null) refresh(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        PlanetRegionHudState.clearTracked(event.getPlayer().getUniqueId());
    }
}
