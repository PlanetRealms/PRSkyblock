package com.planetrealms.skyblock.planet.region.quest;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.block.BlockBreakHandler;
import com.planetrealms.skyblock.planet.region.event.PlanetPlayerRegionEnterEvent;
import io.papermc.paper.event.inventory.ItemCraftedEvent;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import io.papermc.paper.event.player.PlayerTradeEvent;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.DoubleChest;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.NotNullByDefault;

import com.planetrealms.skyblock.loot.event.FishingLootDropEvent;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.MushroomCow;
import org.bukkit.entity.Pig;
import org.bukkit.entity.TropicalFish;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.event.player.PlayerBucketEntityEvent;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Native sources count successful actions at MONITOR; crafting uses Paper's post-craft event. */
@PRListener
@NotNullByDefault
public final class QuestEventListener implements Listener {
    private record Placer(Player player, Location loc, long time) {}
    private static @Nullable Placer lastPlacer;
    private static final Map<UUID, Player> recentPigRiders = new HashMap<>();

    public static void recordExp(Player player, int amount) {
        if (amount > 0 && QuestTracker.hasSource(player, "XP_GAIN")) {
            QuestTracker.emit(
                    player,
                    "XP_GAIN",
                    amount,
                    QuestTracker.attributes(player, player.getLocation())
            );
        }
    }

    public QuestEventListener() {
        BlockBreakHandler.registerInternalHandler(EventPriority.MONITOR, this::onBreak);
    }

    private void item(Player player, String source, ItemStack item, double amount) {
        if (!QuestTracker.hasSource(player, source)) return;
        final var attributes = QuestTracker.attributes(player, player.getLocation());
        attributes.put("material", item.getType().name());
        if (item.getItemMeta() instanceof LeatherArmorMeta leather) {
            for (DyeColor dye : DyeColor.values()) {
                if (!dye.getColor().equals(leather.getColor())) continue;
                attributes.put("dye", dye.name());
                attributes.put("variant", item.getType().name() + "/" + dye.name());
            }
        }
        QuestTracker.emit(player, source, amount, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onCraft(ItemCraftedEvent event) {
        this.item(event.getPlayer(), "ITEM_CRAFT", event.getCraftedItem(), event.getCraftedItem().getAmount());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent event) {
        this.item(event.getPlayer(), "ITEM_CONSUME", event.getItem(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        this.item(event.getEnchanter(), "ITEM_ENCHANT", event.getItem(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onItemBreak(PlayerItemBreakEvent event) {
        this.item(event.getPlayer(), "ITEM_BREAK", event.getBrokenItem(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (!event.canBuild()) return;
        if (Set.of(Material.CARVED_PUMPKIN, Material.JACK_O_LANTERN, Material.WITHER_SKELETON_SKULL).contains(event.getBlock().getType())) {
            lastPlacer = new Placer(event.getPlayer(), event.getBlock().getLocation(), System.currentTimeMillis());
        }
        final var attributes = QuestTracker.attributes(event.getPlayer(), event.getBlock().getLocation());
        attributes.put("material", event.getBlock().getType().name());
        QuestTracker.emit(event.getPlayer(), "BLOCK_PLACE", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (event.isCancelled() || !QuestTracker.hasSource(event.getPlayer(), "BLOCK_BREAK")) return;
        final var player = event.getPlayer();
        final var attributes = QuestTracker.attributes(player, event.getBlock().getLocation());
        attributes.put("material", event.getBlock().getType().name());
        attributes.put("weapon", player.getInventory().getItemInMainHand().getType().name());
        attributes.put("silkTouch", player.getInventory().getItemInMainHand().containsEnchantment(Enchantment.SILK_TOUCH));
        QuestTracker.emit(player, "BLOCK_BREAK", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (!(event.getBreeder() instanceof Player player)) return;
        final var attributes = QuestTracker.attributes(player, event.getEntity().getLocation());
        attributes.put("entity", event.getEntity().getType().name());
        if (event.getEntity() instanceof MushroomCow cow) {
            attributes.put("variant", cow.getVariant().name());
        }
        QuestTracker.emit(player, "ENTITY_BREED", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        final var attributes = QuestTracker.attributes(event.getPlayer(), event.getEntity().getLocation());
        attributes.put("entity", event.getEntity().getType().name());
        if (event.getEntity() instanceof MushroomCow cow) {
            attributes.put("variant", cow.getVariant().name());
        }
        QuestTracker.emit(event.getPlayer(), "ENTITY_SHEAR", 1, attributes);
    }

    /** Called by the stack death pipeline after final stack modifiers have run. */
    public static void recordKill(Player player, LivingEntity entity, int killed) {
        if (!QuestTracker.hasSource(player, "ENTITY_KILL")) return;
        final var attributes = QuestTracker.attributes(player, entity.getLocation());
        attributes.put("entity", entity.getType().name());
        final ItemStack[] storage = player.getInventory().getStorageContents();
        Material storageMaterial = null;
        Set<String> enchantments = null;
        boolean full = true;
        for (ItemStack item : storage) {
            if (item == null || item.getType().isAir()) {
                full = false;
                break;
            }
            if (storageMaterial == null) storageMaterial = item.getType();
            if (storageMaterial != item.getType()) {
                full = false;
                break;
            }
            final Set<String> current = item.getEnchantments().entrySet().stream()
                    .map(entry -> entry.getKey().getKey() + "@" + entry.getValue())
                    .collect(Collectors.toSet());
            if (enchantments == null) enchantments = new HashSet<>(current);
            else enchantments.retainAll(current);
        }
        if (full && storageMaterial != null) {
            attributes.put("storageMaterial", storageMaterial.name());
            attributes.put("storageEnchantment", enchantments == null ? Set.of() : enchantments);
        }
        // Never infer a projectile's weapon from the item held at impact.
        if (entity.getLastDamageCause() instanceof EntityDamageByEntityEvent damage) {
            if (damage.getDamager().equals(player))
                attributes.put("weapon", player.getInventory().getItemInMainHand().getType().name());
            if (damage.getDamager() instanceof Projectile projectile && player.equals(projectile.getShooter())) {
                attributes.put("projectile", projectile.getType().name());
                if (projectile instanceof Trident) attributes.put("weapon", Material.TRIDENT.name());
            }
        }
        if (killed > 0) QuestTracker.emit(player, "ENTITY_KILL", killed, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getFinalDamage() <= 0) return;
        final double health = player.getHealth() - event.getFinalDamage();
        if (health <= 0) return;
        final var attributes = QuestTracker.attributes(player, player.getLocation());
        attributes.put("cause", event.getCause().name());
        attributes.put("health", health);
        QuestTracker.emit(player, "PLAYER_DAMAGE", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onExperience(PlayerExpChangeEvent event) {
        if (event.getAmount() > 0)
            QuestTracker.emit(
                    event.getPlayer(),
                    "XP_GAIN",
                    event.getAmount(),
                    QuestTracker.attributes(event.getPlayer(), event.getPlayer().getLocation())
            );
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExplosion(EntityExplodeEvent event) {
        if (!(event.getEntity() instanceof TNTPrimed tnt) || !(tnt.getSource() instanceof Player player)) return;
        QuestTracker.emit(player, "TNT_DETONATE", 1, QuestTracker.attributes(player, event.getLocation()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucket(PlayerBucketFillEvent event) {
        if (event.getItemStack() != null) this.item(event.getPlayer(), "BUCKET_FILL", event.getItemStack(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTrade(PlayerTradeEvent event) {
        final var attributes = QuestTracker.attributes(event.getPlayer(), event.getPlayer().getLocation());
        attributes.put("entity", event.getMerchant().getType().name());
        attributes.put("material", event.getTrade().getResult().getType().name());
        QuestTracker.emit(event.getPlayer(), "VILLAGER_TRADE", 1, attributes);
        final var ingredients = event.getTrade().getIngredients();
        for (int index = 0; index < ingredients.size(); index++) {
            final ItemStack ingredient = index == 0 ? event.getTrade().getAdjustedIngredient1() : ingredients.get(index);
            attributes.put("material", ingredient.getType().name());
            QuestTracker.emit(event.getPlayer(), "TRADE_SPEND", ingredient.getAmount(), attributes);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onContainer(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player) || !(event.getInventory().getHolder() instanceof DoubleChest)) return;
        if (!QuestTracker.hasSource(player, "INVENTORY")) return;
        final var attributes = QuestTracker.attributes(player, player.getLocation());
        attributes.put("__container", event.getInventory().getContents());
        QuestTracker.emit(player, "INVENTORY", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventory(PlayerInventorySlotChangeEvent event) {
        if (QuestTracker.hasSource(event.getPlayer(), "INVENTORY"))
            QuestTracker.emit(
                    event.getPlayer(),
                    "INVENTORY",
                    1,
                    QuestTracker.attributes(event.getPlayer(), event.getPlayer().getLocation())
            );
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRegion(PlanetPlayerRegionEnterEvent event) {
        final var player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;
        QuestTracker.emit(player, "REGION_ENTER", 1, QuestTracker.attributes(player, event.getDestination()));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN
                || event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM
                || event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.BUILD_WITHER) {
            final Placer placer = lastPlacer;
            if (placer != null && System.currentTimeMillis() - placer.time() <= 2000
                    && placer.loc().getWorld().equals(event.getLocation().getWorld())) {
                if (QuestTracker.hasSource(placer.player(), "ENTITY_BUILD")) {
                    final var attributes = QuestTracker.attributes(placer.player(), event.getLocation());
                    attributes.put("entity", event.getEntity().getType().name());
                    QuestTracker.emit(placer.player(), "ENTITY_BUILD", 1, attributes);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSmith(SmithItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        final ItemStack result = event.getCurrentItem();
        if (result == null || result.getType().isAir()) return;
        if (!QuestTracker.hasSource(player, "ITEM_SMITH")) return;
        final var attributes = QuestTracker.attributes(player, player.getLocation());
        attributes.put("material", result.getType().name());
        if (result.getItemMeta() instanceof ArmorMeta armor && armor.hasTrim()) {
            final ArmorTrim trim = armor.getTrim();
            if (trim != null) {
                attributes.put("trim", trim.getPattern().key().asString());
                attributes.put("trimMaterial", trim.getMaterial().key().asString());
            }
        }
        QuestTracker.emit(player, "ITEM_SMITH", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFishingSuccess(PlayerFishingSuccessEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null || !QuestTracker.hasSource(player, "FISH_CATCH")) return;
        final var attributes = QuestTracker.attributes(player, player.getLocation());
        attributes.put("waterCatch", true);
        QuestTracker.emit(player, "FISH_CATCH", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFishingLoot(FishingLootDropEvent event) {
        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null || !QuestTracker.hasSource(player, "FISH_CATCH")) return;
        final var baseAttributes = QuestTracker.attributes(player, player.getLocation());
        for (ItemStack drop : event.getDrops()) {
            if (drop == null || drop.getType().isAir()) continue;
            final var attributes = new HashMap<>(baseAttributes);
            attributes.put("material", drop.getType().name());
            QuestTracker.emit(player, "FISH_CATCH", drop.getAmount(), attributes);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        final Block block = event.getBlock();
        final var instance = com.planetrealms.skyblock.PRSkyblock.INSTANCE.getPlanetManager().getInstanceFromWorld(block.getWorld().getName());
        if (instance == null) return;
        final var planet = instance.getPlanetData();
        final var members = block.getWorld().getPlayers().stream()
                .filter(p -> planet.isMember(p.getUniqueId(), true))
                .toList();
        if (members.isEmpty()) return;
        final Player actor = members.getFirst();
        if (!QuestTracker.hasSource(actor, "POTION_BREW")) return;
        final var baseAttributes = QuestTracker.attributes(actor, block.getLocation());
        for (ItemStack result : event.getResults()) {
            if (result == null || result.getType().isAir()) continue;
            final var attributes = new HashMap<>(baseAttributes);
            attributes.put("material", result.getType().name());
            QuestTracker.emit(actor, "POTION_BREW", result.getAmount(), attributes);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFertilize(BlockFertilizeEvent event) {
        final Player player = event.getPlayer();
        if (player == null || !QuestTracker.hasSource(player, "BLOCK_FERTILIZE")) return;
        final var attributes = QuestTracker.attributes(player, event.getBlock().getLocation());
        attributes.put("material", event.getBlock().getType().name());
        QuestTracker.emit(player, "BLOCK_FERTILIZE", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBucketEntity(PlayerBucketEntityEvent event) {
        final Player player = event.getPlayer();
        if (!QuestTracker.hasSource(player, "BUCKET_ENTITY")) return;
        final var attributes = QuestTracker.attributes(player, event.getEntity().getLocation());
        attributes.put("entity", event.getEntity().getType().name());
        attributes.put("material", event.getEntityBucket().getType().name());
        if (event.getEntity() instanceof TropicalFish fish) {
            final String variant = fish.getPattern().name() + "/" + fish.getBodyColor().name() + "/" + fish.getPatternColor().name();
            attributes.put("variant", variant);
        }
        QuestTracker.emit(player, "BUCKET_ENTITY", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDismount(EntityDismountEvent event) {
        if (event.getDismounted() instanceof Pig pig && event.getEntity() instanceof Player player) {
            recentPigRiders.put(pig.getUniqueId(), player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        if (entity instanceof Pig pig) {
            Player rider = null;
            for (var passenger : pig.getPassengers()) {
                if (passenger instanceof Player player) {
                    rider = player;
                    break;
                }
            }
            if (rider == null) rider = recentPigRiders.remove(pig.getUniqueId());
            if (rider != null && pig.getLastDamageCause() != null
                    && pig.getLastDamageCause().getCause() == EntityDamageEvent.DamageCause.FALL) {
                if (QuestTracker.hasSource(rider, "ENTITY_MOUNT_DEATH")) {
                    final var attributes = QuestTracker.attributes(rider, pig.getLocation());
                    attributes.put("entity", "PIG");
                    attributes.put("cause", "FALL");
                    QuestTracker.emit(rider, "ENTITY_MOUNT_DEATH", 1, attributes);
                }
            }
        }
    }
}
