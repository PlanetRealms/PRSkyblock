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

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Native sources count successful actions at MONITOR; crafting uses Paper's post-craft event. */
@PRListener
@NotNullByDefault
public final class QuestEventListener implements Listener {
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
        QuestTracker.emit(player, "ENTITY_BREED", 1, attributes);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        final var attributes = QuestTracker.attributes(event.getPlayer(), event.getEntity().getLocation());
        attributes.put("entity", event.getEntity().getType().name());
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
}
