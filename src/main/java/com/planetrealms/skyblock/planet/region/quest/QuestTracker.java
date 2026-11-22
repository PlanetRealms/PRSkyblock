package com.planetrealms.skyblock.planet.region.quest;

import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.PlanetRegionsConfig;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetQuestRequirement;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Owner-server writes only. Integrations emit successful domain actions through this boundary. */
@NotNullByDefault
public final class QuestTracker {
    private record Target(String region, RemotePlanetQuestRequirement requirement) {
    }

    private record Session(UUID planet, String key, long period) {
    }

    private static final Map<PlanetRegionsConfig, Map<String, List<Target>>> INDEX = new WeakHashMap<>();
    private static final Map<UUID, Map<Session, Double>> SESSIONS = new HashMap<>();
    private static final Set<PlanetData> DIRTY = new HashSet<>();

    private QuestTracker() {
    }

    public static @Nullable PlanetData planet(Player player) {
        if (!player.isOnline()) return null;
        if (player.getGameMode() != GameMode.SURVIVAL && player.getGameMode() != GameMode.ADVENTURE) return null;
        final var instance = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
        if (instance == null || !instance.getPlanetData().isMember(player.getUniqueId(), true)) return null;
        return instance.getPlanetData();
    }

    public static boolean hasSource(Player player, String source) {
        final PlanetData planet = QuestTracker.planet(player);
        return planet != null && QuestTracker.targets(planet, source).stream().anyMatch(target ->
                planet.getUnlockedRegions().contains(target.region()) && !planet.getRewardedRegions().contains(target.region())
        );
    }

    private static List<Target> targets(PlanetData planet, String source) {
        final var config = planet.getPlanetConfig().regionsConfig();
        return INDEX.computeIfAbsent(
                config,
                regions -> {
                    final Map<String, List<Target>> index = new HashMap<>();
                    for (var region : regions.getRegions().values()) {
                        for (var entry : PlanetRegionProgress.entries(region)) {
                            if (entry.requirement().requirement() instanceof RemotePlanetQuestRequirement quest)
                                index.computeIfAbsent(quest.getSpec().source(), _ -> new ArrayList<>()).add(new Target(region.id(), quest));
                        }
                    }
                    return index;
                }
        ).getOrDefault(source, List.of());
    }

    public static Map<String, Object> attributes(Player player, Location location) {
        final Map<String, Object> attributes = new HashMap<>();
        attributes.put("__world", location.getWorld().getUID().toString());
        attributes.put("x", location.getBlockX());
        attributes.put("y", location.getBlockY());
        attributes.put("z", location.getBlockZ());
        attributes.put("environment", location.getWorld().getEnvironment().name());
        attributes.put("biome", location.getBlock().getBiome().getKey().toString());
        final Set<String> effects = new HashSet<>();
        player.getActivePotionEffects().forEach(effect -> effects.add(effect.getType().getKey().toString()));
        attributes.put("effect", effects);
        attributes.put("block", location.getBlock().getType().name());
        attributes.put("fireResistance", player.hasPotionEffect(PotionEffectType.FIRE_RESISTANCE));
        attributes.put("freezing", player.getFreezeTicks() > 0);
        final PlanetData planet = QuestTracker.planet(player);
        if (planet != null) {
            final var region = planet.getPlanetConfig().regionsConfig().regionAt(location.getBlockX(), location.getBlockZ());
            if (region != null) attributes.put("region", region.id());
        }
        return attributes;
    }

    public static void emit(Player player, String source, double quantity, Map<String, Object> attributes) {
        if (!Bukkit.isPrimaryThread()) throw new IllegalStateException("Quest events must run on the primary thread");
        QuestSources.fields(source);
        if (!Double.isFinite(quantity) || quantity < 0) throw new IllegalArgumentException("Invalid quest quantity");
        final PlanetData planet = QuestTracker.planet(player);
        if (planet == null) {
            QuestTracker.reset(player.getUniqueId());
            return;
        }
        if (!player.getWorld().getUID().toString().equals(attributes.get("__world"))) return;
        for (Target target : QuestTracker.targets(planet, source)) {
            if (!planet.getUnlockedRegions().contains(target.region()) || planet.getRewardedRegions().contains(target.region())) continue;
            final var requirement = target.requirement();
            final QuestSpec spec = requirement.getSpec();
            final long period = PlanetRegionProgress.currentPeriod(requirement.getPeriod());
            final Session session = new Session(planet.getPlanetId(), requirement.getKey(), period);
            final var sessions = SESSIONS.computeIfAbsent(player.getUniqueId(), _ -> new HashMap<>());
            // Rollover discards unfinished sessions; members never share a continuous total.
            sessions.keySet().removeIf(key -> key.key().equals(session.key()) && !key.equals(session));
            if (!spec.matches(attributes)) {
                sessions.remove(session);
                continue;
            }
            if (quantity <= 0) continue;
            double value = quantity;
            if (spec.type().equals("INVENTORY")) {
                if (spec.slots().equals("DOUBLE_CHEST") && !(attributes.get("__container") instanceof ItemStack[])) continue;
                final var inventory = player.getInventory();
                final var contents = switch (spec.slots()) {
                    case "STORAGE" -> inventory.getStorageContents();
                    case "ARMOR" -> inventory.getArmorContents();
                    case "DOUBLE_CHEST" -> (ItemStack[]) attributes.get("__container");
                    default -> inventory.getContents();
                };
                if (!spec.matchesInventory(contents)) continue;
                value = 1;
            } else if (spec.continuous()) {
                value = Math.min(spec.amount(), sessions.getOrDefault(session, 0d) + quantity);
                sessions.put(session, value);
            }
            final String variant = attributes.getOrDefault(spec.distinctBy(), "").toString();
            final QuestState previous = planet.getQuestState(requirement.getKey());
            final QuestState next = previous.advance(period, value, variant, spec);
            if (next.getPeriod() == previous.getPeriod() && next.getValue() == previous.getValue()) continue;
            planet.setQuestProgress(requirement.getKey(), next);
            DIRTY.add(planet);
        }
    }

    public static void prune(Player player) {
        final var sessions = SESSIONS.get(player.getUniqueId());
        if (sessions == null || sessions.isEmpty()) return;
        final PlanetData planet = QuestTracker.planet(player);
        if (planet == null) {
            QuestTracker.reset(player.getUniqueId());
            return;
        }
        final Set<Session> active = new HashSet<>();
        for (String source : List.of("DISTANCE", "DURATION")) {
            for (Target target : QuestTracker.targets(planet, source)) {
                if (!planet.getUnlockedRegions().contains(target.region()) || planet.getRewardedRegions().contains(target.region())) continue;
                final var requirement = target.requirement();
                active.add(new Session(planet.getPlanetId(), requirement.getKey(), PlanetRegionProgress.currentPeriod(requirement.getPeriod())));
            }
        }
        sessions.keySet().retainAll(active);
    }

    public static void reset(UUID player) {
        SESSIONS.remove(player);
    }

    public static void shutdown(PlanetData planet) {
        SESSIONS.values().forEach(sessions -> sessions.keySet().removeIf(session -> session.planet().equals(planet.getPlanetId())));
        if (DIRTY.remove(planet)) planet.postRemoteChange();
    }

    public static void flush() {
        final Set<PlanetData> dirty = Set.copyOf(DIRTY);
        DIRTY.clear();
        dirty.forEach(PlanetData::postRemoteChange);
    }
}
