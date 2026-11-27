package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.loot.event.FishingLootDropEvent;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.activity.context.*;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetInventoryRequirement;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
@NotNullByDefault
public class PlayerPlanetActivityListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final Map<UUID, Location> lastLocations = new ConcurrentHashMap<>();
    private final Map<UUID, Long> recentMounts = new ConcurrentHashMap<>();

    public PlayerPlanetActivityListener() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 20L, 20L, _ -> this.tickMovementAndInventory()));
    }

    public static void recordExp(@Nullable Player player, int amount) {
        if (player == null || amount <= 0) return;
        final PlanetInstance planet = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
        if (planet != null && planet.getPlanetData().isMember(player.getUniqueId(), true)) {
            planet.getPlanetData().recordActivity(new XpGainActivityContext(amount));
        }
    }

    private @Nullable PlanetInstance getMemberPlanet(@Nullable Player player) {
        if (player == null) return null;
        final PlanetInstance planet = planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planet == null || !planet.getPlanetData().isMember(player.getUniqueId(), true)) return null;
        return planet;
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        final ItemStack result = event.getRecipe().getResult();
        if (result == null || result.getType().isAir()) return;

        int quantity = result.getAmount();
        if (event.isShiftClick()) {
            int maxCraftable = Integer.MAX_VALUE;
            for (ItemStack matrixItem : event.getInventory().getMatrix()) {
                if (matrixItem != null && !matrixItem.getType().isAir()) {
                    maxCraftable = Math.min(maxCraftable, matrixItem.getAmount());
                }
            }
            if (maxCraftable != Integer.MAX_VALUE && maxCraftable > 0) {
                quantity *= maxCraftable;
            }
        }

        planet.getPlanetData().recordActivity(new CraftActivityContext(result.getType(), quantity));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBreed(EntityBreedEvent event) {
        if (!(event.getBreeder() instanceof Player player)) return;
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        planet.getPlanetData().recordActivity(new BreedActivityContext(event.getEntityType(), 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onShear(PlayerShearEntityEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        final Entity entity = event.getEntity();
        final String variant = entity instanceof MushroomCow cow ? cow.getVariant().name() : null;
        planet.getPlanetData().recordActivity(new ShearActivityContext(entity.getType(), variant, 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockPlace(BlockPlaceEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        final Material mat = event.getBlockPlaced().getType();
        final Location loc = event.getBlockPlaced().getLocation();
        planet.getPlanetData().recordActivity(new BlockPlaceActivityContext(mat, loc, 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        final Material mat = event.getBlock().getType();
        final ItemStack hand = player.getInventory().getItemInMainHand();
        final boolean silkTouch = hand.containsEnchantment(Enchantment.SILK_TOUCH);
        final String effect = player.hasPotionEffect(PotionEffectType.MINING_FATIGUE) ? "mining_fatigue" : null;
        final String tool = hand.getType().name().endsWith("_SWORD") ? "sword"
                : (hand.getType() == Material.SHEARS ? "shears" : null);

        planet.getPlanetData().recordActivity(new BlockBreakActivityContext(mat, tool, silkTouch, effect, 1));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemBreak(PlayerItemBreakEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        planet.getPlanetData().recordActivity(new ItemBreakActivityContext(event.getBrokenItem().getType(), 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        final double finalHealth = player.getHealth() - event.getFinalDamage();
        if (finalHealth > 0 && finalHealth <= 1.0) {
            planet.getPlanetData().recordActivity(new PlayerDamageActivityContext(event.getCause(), true, 1));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onExplode(EntityExplodeEvent event) {
        if (event.getEntityType() == EntityType.TNT) {
            final PlanetInstance planet = planetManager.getInstanceFromWorld(event.getLocation().getWorld().getName());
            if (planet != null) {
                planet.getPlanetData().recordActivity(new TntDetonateActivityContext(1));
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onEnchant(EnchantItemEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getEnchanter());
        if (planet == null) return;

        planet.getPlanetData().recordActivity(new EnchantActivityContext(1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onSmith(SmithItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        final ItemStack result = event.getCurrentItem();
        String trimPattern = null;
        if (result != null && result.getItemMeta() instanceof ArmorMeta armorMeta && armorMeta.hasTrim()) {
            final ArmorTrim trim = armorMeta.getTrim();
            if (trim != null) {
                trimPattern = trim.getPattern().getKey().asString();
            }
        }
        planet.getPlanetData().recordActivity(new SmithActivityContext(trimPattern, 1));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN
                || event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM
                || event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_WITHER) {
            final PlanetInstance planet = planetManager.getInstanceFromWorld(event.getLocation().getWorld().getName());
            if (planet != null) {
                planet.getPlanetData().recordActivity(new EntityBuildActivityContext(event.getEntityType(), 1));
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBucketEntity(PlayerBucketEntityEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        final Entity entity = event.getEntity();
        String variant = null;
        if (entity instanceof TropicalFish fish) {
            variant = fish.getPattern().name() + "_" + fish.getBodyColor().name() + "_" + fish.getPatternColor().name();
        }
        planet.getPlanetData().recordActivity(new BucketEntityActivityContext(entity.getType(), variant, 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onConsume(PlayerItemConsumeEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        final Material mat = event.getItem().getType();
        planet.getPlanetData().recordActivity(new ConsumeActivityContext(mat, mat.isEdible(), 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onFertilize(BlockFertilizeEvent event) {
        if (event.getPlayer() == null) return;
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null) return;

        final Location loc = event.getBlock().getLocation();
        String matchedRegion = null;
        for (final var reg : planet.getPlanetData().getPlanetConfig().regionsConfig().getRegions().values()) {
            if (reg.border().contains(loc.getBlockX(), loc.getBlockZ())) {
                matchedRegion = reg.id();
                break;
            }
        }
        planet.getPlanetData().recordActivity(new FertilizeActivityContext(matchedRegion, 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBrew(BrewEvent event) {
        final PlanetInstance planet = planetManager.getInstanceFromWorld(event.getBlock().getWorld().getName());
        if (planet != null) {
            planet.getPlanetData().recordActivity(new PotionBrewActivityContext(1));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onMountDeath(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(entity.getWorld().getName());
        if (planet == null) return;

        final Long dismountTime = recentMounts.get(entity.getUniqueId());
        final boolean recentlyMounted = dismountTime != null && (System.currentTimeMillis() - dismountTime) < 5000;
        if (recentlyMounted && entity.getLastDamageCause() != null) {
            final EntityDamageEvent.DamageCause cause = entity.getLastDamageCause().getCause();
            planet.getPlanetData().recordActivity(new MountDeathActivityContext(entity.getType(), cause, 1));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDismount(EntityDismountEvent event) {
        recentMounts.put(event.getDismounted().getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onFishingSuccess(PlayerFishingSuccessEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        planet.getPlanetData().recordActivity(new FishCatchActivityContext(null, true, 1));
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onFishingLoot(FishingLootDropEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        final PlanetInstance planet = getMemberPlanet(player);
        if (planet == null) return;

        for (final ItemStack item : event.getDrops()) {
            if (item != null && !item.getType().isAir()) {
                planet.getPlanetData().recordActivity(new FishCatchActivityContext(item.getType(), true, item.getAmount()));
            }
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onExpChange(PlayerExpChangeEvent event) {
        final PlanetInstance planet = getMemberPlanet(event.getPlayer());
        if (planet == null || event.getAmount() <= 0) return;

        planet.getPlanetData().recordActivity(new XpGainActivityContext(event.getAmount()));
    }

    private void tickMovementAndInventory() {
        for (final PlanetInstance planet : planetManager.getValues()) {
            final PlanetData data = planet.getPlanetData();
            for (final Player player : planet.getWorldInstance().getBukkitWorld().getPlayers()) {
                if (!data.isMember(player.getUniqueId(), true)) continue;

                // 1. Distance tracking
                final Location current = player.getLocation();
                final Location prev = lastLocations.put(player.getUniqueId(), current);
                if (prev != null && prev.getWorld().equals(current.getWorld())) {
                    final double dist = prev.distance(current);
                    if (dist > 0 && dist < 16.0) {
                        if (player.isInsideVehicle() && player.getVehicle() != null) {
                            final Entity vehicle = player.getVehicle();
                            data.recordActivity(new DistanceActivityContext(vehicle.getType(), false, false, true, (long) dist));
                        } else if (player.isSwimming()) {
                            data.recordActivity(new DistanceActivityContext(null, true, false, false, (long) dist));
                        } else if (player.getLocation().subtract(0, 1, 0).getBlock().getType().name().contains("ICE")) {
                            data.recordActivity(new DistanceActivityContext(null, false, true, false, (long) dist));
                        }
                    }
                }

                // 2. Duration tracking
                if (player.hasPotionEffect(PotionEffectType.POISON)) {
                    data.recordActivity(new DurationActivityContext("POISON", 1));
                }
                if (player.isInPowderedSnow() && player.getFreezeTicks() == 0) {
                    data.recordActivity(new DurationActivityContext("POWDER_SNOW", 1));
                }

                // 3. Inventory condition checks
                checkInventoryRequirements(player, planet);
            }
        }
    }

    private void checkInventoryRequirements(Player player, PlanetInstance planet) {
        final PlanetData data = planet.getPlanetData();
        final var config = data.getPlanetConfig().regionsConfig();
        for (final String regionId : data.getUnlockedRegions()) {
            final PlanetRegionConfig region = config.getRegions().get(regionId);
            if (region == null) continue;

            for (final var entry : PlanetRegionProgress.entries(region)) {
                if (entry.requirement().requirement() instanceof RemotePlanetInventoryRequirement invReq) {
                    if (data.getActivities().hasCompletedInventory(invReq.getKey())) continue;

                    if (matchesInventory(player, invReq)) {
                        data.recordActivity(new InventoryActivityContext(invReq.getKey()));
                    }
                }
            }
        }
    }

    private boolean matchesInventory(Player player, RemotePlanetInventoryRequirement req) {
        final ItemStack[] contents = player.getInventory().getContents();
        final Map<Material, Integer> counts = new HashMap<>();
        for (ItemStack item : contents) {
            if (item != null && !item.getType().isAir()) {
                counts.merge(item.getType(), item.getAmount(), Integer::sum);
            }
        }

        if (req.getExactAny() > 0) {
            return counts.containsValue(req.getExactAny());
        }

        if (req.getItems() != null && !req.getItems().isEmpty()) {
            return req.getItems().entrySet().stream()
                    .allMatch(e -> counts.getOrDefault(e.getKey(), 0) >= e.getValue());
        }

        return false;
    }
}
