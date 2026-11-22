package com.planetrealms.skyblock.planet.region.quest;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.skyblock.planet.event.PlanetShutdownEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Continuous sessions are deliberately transient: reconnect, transfer and restart start a new run. */
@PRListener
@NotNullByDefault
public final class QuestSessionListener implements Listener {
    private int ticks;

    public QuestSessionListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 1, 1, _ -> this.sample()));
    }

    private Map<String, Object> attributes(Player player, Location location) {
        final var attributes = QuestTracker.attributes(player, location);
        final var vehicle = player.getVehicle();
        if (vehicle != null) attributes.put("vehicle", vehicle.getType().name());
        attributes.put("vehicleOwner", vehicle instanceof Tameable tameable && tameable.getOwnerUniqueId() != null
                && tameable.getOwnerUniqueId().equals(player.getUniqueId()));
        attributes.put("surface", location.clone().subtract(0, 0.1, 0).getBlock().getType().name());
        attributes.put(
                "movement",
                vehicle != null ? "RIDING" : player.isSwimming() ? "SWIMMING" : player.isOnGround() ? "WALKING" : "AIRBORNE"
        );
        return attributes;
    }

    private void sample() {
        this.ticks++;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.isDead() || QuestTracker.planet(player) == null) {
                QuestTracker.reset(player.getUniqueId());
                continue;
            }
            QuestTracker.prune(player);
            if (QuestTracker.hasSource(player, "DURATION"))
                QuestTracker.emit(player, "DURATION", 0.05, this.attributes(player, player.getLocation()));
            if (this.ticks % 20 == 0 && QuestTracker.hasSource(player, "INVENTORY"))
                QuestTracker.emit(player, "INVENTORY", 1, QuestTracker.attributes(player, player.getLocation()));
        }
        if (this.ticks % 20 == 0) QuestTracker.flush();
    }

    private void move(Player player, Location from, Location to) {
        if (!from.getWorld().equals(to.getWorld()) || from.distanceSquared(to) > 256) {
            QuestTracker.reset(player.getUniqueId());
            return;
        }
        if (!QuestTracker.hasSource(player, "DISTANCE")) return;
        QuestTracker.emit(player, "DISTANCE", from.distance(to), this.attributes(player, to));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (event instanceof PlayerTeleportEvent || event.getPlayer().getVehicle() != null) return;
        this.move(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onVehicleMove(VehicleMoveEvent event) {
        for (var passenger : event.getVehicle().getPassengers())
            if (passenger instanceof Player player) this.move(player, event.getFrom(), event.getTo());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        QuestTracker.reset(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDismount(EntityDismountEvent event) {
        if (event.getEntity() instanceof Player player) QuestTracker.reset(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onVehicleTeleport(EntityTeleportEvent event) {
        for (var passenger : event.getEntity().getPassengers())
            if (passenger instanceof Player player) QuestTracker.reset(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameMode(PlayerGameModeChangeEvent event) {
        QuestTracker.reset(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEffectRemoval(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getOldEffect() == null || event.getNewEffect() != null) return;
        // Observe removals even when another plugin reapplies the effect before the next sample.
        final var attributes = this.attributes(player, player.getLocation());
        final Set<String> effects = new HashSet<>();
        player.getActivePotionEffects().forEach(effect -> effects.add(effect.getType().getKey().toString()));
        effects.remove(event.getOldEffect().getType().getKey().toString());
        attributes.put("effect", effects);
        if (event.getOldEffect().getType().equals(PotionEffectType.FIRE_RESISTANCE)) attributes.put("fireResistance", false);
        QuestTracker.emit(player, "DURATION", 0, attributes);
        QuestTracker.emit(player, "DISTANCE", 0, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        QuestTracker.reset(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        QuestTracker.reset(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShutdown(PlanetShutdownEvent event) {
        QuestTracker.shutdown(event.getPlanetInstance().getPlanetData());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        QuestTracker.reset(event.getPlayer().getUniqueId());
        QuestTracker.flush();
    }
}
