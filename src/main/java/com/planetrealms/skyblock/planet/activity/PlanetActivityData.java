package com.planetrealms.skyblock.planet.activity;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.activity.context.*;
import lombok.ToString;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Strongly-typed activity data storage for planets.
 * Tracks member actions, breaks, crafts, kills, and achievements on the planet.
 */
@Entity
@ToString
@NotNullByDefault
public class PlanetActivityData {
    // Block break tracking
    private Map<Material, Long> blocksBroken = new HashMap<>();
    private Map<Material, Long> silkTouchBlocksBroken = new HashMap<>();
    private Map<String, Long> effectBlocksBroken = new HashMap<>();
    private Map<Material, Long> swordBlocksBroken = new HashMap<>();
    private long shearsLeavesBroken;
    private long totalBlocksBroken;

    // Block place tracking
    private Map<Material, Long> blocksPlaced = new HashMap<>();
    private Set<String> blockPlaceLocations = new HashSet<>();
    private long totalBlocksPlaced;

    // Entity kill tracking
    private Map<EntityType, Long> entityKills = new HashMap<>();
    private Map<Material, Long> weaponKills = new HashMap<>();
    private Map<String, Long> entityWeaponKills = new HashMap<>();
    private Map<EntityType, Long> bareHandsKills = new HashMap<>();
    private long totalBareHandsKills;
    private long totalEntityKills;

    // Entity interactions
    private Map<EntityType, Long> breeds = new HashMap<>();
    private long totalBreeds;

    private Map<EntityType, Long> shears = new HashMap<>();
    private Map<String, Long> variantShears = new HashMap<>();

    private Map<EntityType, Long> bucketEntities = new HashMap<>();
    private Set<String> bucketVariants = new HashSet<>();

    private Map<EntityType, Long> entityBuilds = new HashMap<>();

    private Map<String, Long> mountDeaths = new HashMap<>();

    // Items & Crafting
    private Map<Material, Long> itemsCrafted = new HashMap<>();
    private long totalItemsCrafted;

    private Map<Material, Long> itemsConsumed = new HashMap<>();
    private Set<Material> distinctFoodsConsumed = new HashSet<>();
    private long totalItemsConsumed;

    private Map<Material, Long> itemsBroken = new HashMap<>();
    private long totalItemsBroken;

    private Set<String> smithTrims = new HashSet<>();
    private long totalSmiths;

    private Map<Material, Long> tradeSpent = new HashMap<>();
    private long totalTradeSpent;

    // Fishing
    private Map<Material, Long> fishCaught = new HashMap<>();
    private long waterFishCaught;
    private long totalFishCaught;

    // Movement & Environment
    private Map<EntityType, Long> vehicleDistance = new HashMap<>();
    private Map<EntityType, Long> vehicleDistanceContinuous = new HashMap<>();
    private long swimmingDistance;
    private long iceDistance;

    private Map<DamageCause, Long> damageHalfHeart = new HashMap<>();

    private Map<String, Long> durationConditions = new HashMap<>();

    // Miscellaneous
    private long tntDetonated;
    private long enchantsCompleted;
    private long potionsBrewed;
    private long xpGained;
    private Map<String, Long> regionFertilizes = new HashMap<>();
    private long totalFertilizes;
    private Set<String> completedInventoryKeys = new HashSet<>();

    public PlanetActivityData() {
    }

    public PlanetActivityData(PlanetActivityData other) {
        if (other.blocksBroken != null) this.blocksBroken.putAll(other.blocksBroken);
        if (other.silkTouchBlocksBroken != null) this.silkTouchBlocksBroken.putAll(other.silkTouchBlocksBroken);
        if (other.effectBlocksBroken != null) this.effectBlocksBroken.putAll(other.effectBlocksBroken);
        if (other.swordBlocksBroken != null) this.swordBlocksBroken.putAll(other.swordBlocksBroken);
        this.shearsLeavesBroken = other.shearsLeavesBroken;
        this.totalBlocksBroken = other.totalBlocksBroken;

        if (other.blocksPlaced != null) this.blocksPlaced.putAll(other.blocksPlaced);
        if (other.blockPlaceLocations != null) this.blockPlaceLocations.addAll(other.blockPlaceLocations);
        this.totalBlocksPlaced = other.totalBlocksPlaced;

        if (other.entityKills != null) this.entityKills.putAll(other.entityKills);
        if (other.weaponKills != null) this.weaponKills.putAll(other.weaponKills);
        if (other.entityWeaponKills != null) this.entityWeaponKills.putAll(other.entityWeaponKills);
        if (other.bareHandsKills != null) this.bareHandsKills.putAll(other.bareHandsKills);
        this.totalBareHandsKills = other.totalBareHandsKills;
        this.totalEntityKills = other.totalEntityKills;

        if (other.breeds != null) this.breeds.putAll(other.breeds);
        this.totalBreeds = other.totalBreeds;

        if (other.shears != null) this.shears.putAll(other.shears);
        if (other.variantShears != null) this.variantShears.putAll(other.variantShears);

        if (other.bucketEntities != null) this.bucketEntities.putAll(other.bucketEntities);
        if (other.bucketVariants != null) this.bucketVariants.addAll(other.bucketVariants);

        if (other.entityBuilds != null) this.entityBuilds.putAll(other.entityBuilds);
        if (other.mountDeaths != null) this.mountDeaths.putAll(other.mountDeaths);

        if (other.itemsCrafted != null) this.itemsCrafted.putAll(other.itemsCrafted);
        this.totalItemsCrafted = other.totalItemsCrafted;

        if (other.itemsConsumed != null) this.itemsConsumed.putAll(other.itemsConsumed);
        if (other.distinctFoodsConsumed != null) this.distinctFoodsConsumed.addAll(other.distinctFoodsConsumed);
        this.totalItemsConsumed = other.totalItemsConsumed;

        if (other.itemsBroken != null) this.itemsBroken.putAll(other.itemsBroken);
        this.totalItemsBroken = other.totalItemsBroken;

        if (other.smithTrims != null) this.smithTrims.addAll(other.smithTrims);
        this.totalSmiths = other.totalSmiths;

        if (other.tradeSpent != null) this.tradeSpent.putAll(other.tradeSpent);
        this.totalTradeSpent = other.totalTradeSpent;

        if (other.fishCaught != null) this.fishCaught.putAll(other.fishCaught);
        this.waterFishCaught = other.waterFishCaught;
        this.totalFishCaught = other.totalFishCaught;

        if (other.vehicleDistance != null) this.vehicleDistance.putAll(other.vehicleDistance);
        if (other.vehicleDistanceContinuous != null) this.vehicleDistanceContinuous.putAll(other.vehicleDistanceContinuous);
        this.swimmingDistance = other.swimmingDistance;
        this.iceDistance = other.iceDistance;

        if (other.damageHalfHeart != null) this.damageHalfHeart.putAll(other.damageHalfHeart);
        if (other.durationConditions != null) this.durationConditions.putAll(other.durationConditions);

        this.tntDetonated = other.tntDetonated;
        this.enchantsCompleted = other.enchantsCompleted;
        this.potionsBrewed = other.potionsBrewed;
        this.xpGained = other.xpGained;

        if (other.regionFertilizes != null) this.regionFertilizes.putAll(other.regionFertilizes);
        this.totalFertilizes = other.totalFertilizes;

        if (other.completedInventoryKeys != null) this.completedInventoryKeys.addAll(other.completedInventoryKeys);
    }

    public PlanetActivityData copy() {
        return new PlanetActivityData(this);
    }

    public void record(PlanetActivityContext context) {
        switch (context) {
            case BlockBreakActivityContext ctx -> recordBlockBreak(ctx.material(), ctx.tool(), ctx.silkTouch(), ctx.effect(), ctx.amount());
            case BlockPlaceActivityContext ctx -> recordBlockPlace(ctx.material(), ctx.location(), ctx.amount());
            case EntityKillActivityContext ctx -> recordKill(ctx.entityType(), ctx.weapon(), ctx.bareHands(), ctx.amount());
            case CraftActivityContext ctx -> recordCraft(ctx.material(), ctx.amount());
            case FishCatchActivityContext ctx -> recordFishCatch(ctx.caughtMaterial(), ctx.waterCatch(), ctx.amount());
            case BreedActivityContext ctx -> recordBreed(ctx.entityType(), ctx.amount());
            case ShearActivityContext ctx -> recordShear(ctx.entityType(), ctx.variant(), ctx.amount());
            case BucketEntityActivityContext ctx -> recordBucketEntity(ctx.entityType(), ctx.variant(), ctx.amount());
            case ConsumeActivityContext ctx -> recordConsume(ctx.material(), ctx.isFood(), ctx.amount());
            case DistanceActivityContext ctx -> recordDistance(ctx.vehicle(), ctx.swimming(), ctx.onIce(), ctx.continuous(), ctx.distance());
            case PlayerDamageActivityContext ctx -> recordDamage(ctx.damageCause(), ctx.halfHeart(), ctx.amount());
            case MountDeathActivityContext ctx -> recordMountDeath(ctx.entityType(), ctx.damageCause(), ctx.amount());
            case ItemBreakActivityContext ctx -> recordItemBreak(ctx.material(), ctx.amount());
            case EntityBuildActivityContext ctx -> recordEntityBuild(ctx.entityType(), ctx.amount());
            case FertilizeActivityContext ctx -> recordFertilize(ctx.regionId(), ctx.amount());
            case SmithActivityContext ctx -> recordSmith(ctx.trimPattern(), ctx.amount());
            case DurationActivityContext ctx -> recordDuration(ctx.condition(), ctx.seconds());
            case InventoryActivityContext ctx -> recordInventory(ctx.requirementKey());
            case TradeSpendActivityContext ctx -> recordTradeSpend(ctx.currency(), ctx.amount());
            case TntDetonateActivityContext ctx -> recordTnt(ctx.amount());
            case EnchantActivityContext ctx -> recordEnchant(ctx.amount());
            case PotionBrewActivityContext ctx -> recordPotionBrew(ctx.amount());
            case XpGainActivityContext ctx -> recordXp(ctx.amount());
            default -> {}
        }
    }

    public void recordBlockBreak(Material material, @Nullable String tool, boolean silkTouch, @Nullable String effect, int amount) {
        if (amount <= 0) return;
        blocksBroken.merge(material, (long) amount, Long::sum);
        totalBlocksBroken += amount;
        if (silkTouch) {
            silkTouchBlocksBroken.merge(material, (long) amount, Long::sum);
        }
        if (effect != null) {
            effectBlocksBroken.merge(effect.toLowerCase() + ":" + material.name(), (long) amount, Long::sum);
        }
        if ("sword".equalsIgnoreCase(tool)) {
            swordBlocksBroken.merge(material, (long) amount, Long::sum);
        }
        if ("shears".equalsIgnoreCase(tool) && material.name().endsWith("_LEAVES")) {
            shearsLeavesBroken += amount;
        }
    }

    public void recordBlockPlace(Material material, @Nullable Location location, int amount) {
        if (amount <= 0) return;
        blocksPlaced.merge(material, (long) amount, Long::sum);
        totalBlocksPlaced += amount;
        if (location != null) {
            blockPlaceLocations.add(material.name() + ":" + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ());
        }
    }

    public void recordKill(@Nullable EntityType entityType, @Nullable Material weapon, boolean bareHands, int amount) {
        if (amount <= 0) return;
        if (entityType != null) {
            entityKills.merge(entityType, (long) amount, Long::sum);
        }
        totalEntityKills += amount;
        if (bareHands) {
            if (entityType != null) {
                bareHandsKills.merge(entityType, (long) amount, Long::sum);
            }
            totalBareHandsKills += amount;
        }
        if (weapon != null) {
            weaponKills.merge(weapon, (long) amount, Long::sum);
            if (entityType != null) {
                entityWeaponKills.merge(entityType.name() + ":" + weapon.name(), (long) amount, Long::sum);
            }
        }
    }

    public void recordCraft(Material material, int amount) {
        if (amount <= 0) return;
        itemsCrafted.merge(material, (long) amount, Long::sum);
        totalItemsCrafted += amount;
    }

    public void recordFishCatch(@Nullable Material caughtMaterial, boolean waterCatch, int amount) {
        if (amount <= 0) return;
        if (caughtMaterial != null) {
            fishCaught.merge(caughtMaterial, (long) amount, Long::sum);
        }
        if (waterCatch) {
            waterFishCaught += amount;
        }
        totalFishCaught += amount;
    }

    public void recordBreed(EntityType entityType, int amount) {
        if (amount <= 0) return;
        breeds.merge(entityType, (long) amount, Long::sum);
        totalBreeds += amount;
    }

    public void recordShear(EntityType entityType, @Nullable String variant, int amount) {
        if (amount <= 0) return;
        shears.merge(entityType, (long) amount, Long::sum);
        if (variant != null) {
            variantShears.merge(entityType.name() + ":" + variant, (long) amount, Long::sum);
        }
    }

    public void recordBucketEntity(EntityType entityType, @Nullable String variant, int amount) {
        if (amount <= 0) return;
        bucketEntities.merge(entityType, (long) amount, Long::sum);
        if (variant != null) {
            bucketVariants.add(entityType.name() + ":" + variant);
        }
    }

    public void recordConsume(Material material, boolean isFood, int amount) {
        if (amount <= 0) return;
        itemsConsumed.merge(material, (long) amount, Long::sum);
        totalItemsConsumed += amount;
        if (isFood) {
            distinctFoodsConsumed.add(material);
        }
    }

    public void recordDistance(@Nullable EntityType vehicle, boolean swimming, boolean onIce, boolean continuous, long distance) {
        if (distance <= 0) return;
        if (vehicle != null) {
            vehicleDistance.merge(vehicle, distance, Long::sum);
            if (continuous) {
                vehicleDistanceContinuous.merge(vehicle, distance, Long::sum);
            }
        }
        if (swimming) {
            swimmingDistance += distance;
        }
        if (onIce) {
            iceDistance += distance;
        }
    }

    public void recordDamage(DamageCause damageCause, boolean halfHeart, int amount) {
        if (amount <= 0) return;
        if (halfHeart) {
            damageHalfHeart.merge(damageCause, (long) amount, Long::sum);
        }
    }

    public void recordMountDeath(EntityType entityType, DamageCause damageCause, int amount) {
        if (amount <= 0) return;
        mountDeaths.merge(entityType.name() + ":" + damageCause.name(), (long) amount, Long::sum);
    }

    public void recordItemBreak(Material material, int amount) {
        if (amount <= 0) return;
        itemsBroken.merge(material, (long) amount, Long::sum);
        totalItemsBroken += amount;
    }

    public void recordEntityBuild(EntityType entityType, int amount) {
        if (amount <= 0) return;
        entityBuilds.merge(entityType, (long) amount, Long::sum);
    }

    public void recordFertilize(@Nullable String regionId, int amount) {
        if (amount <= 0) return;
        if (regionId != null) {
            regionFertilizes.merge(regionId, (long) amount, Long::sum);
        }
        totalFertilizes += amount;
    }

    public void recordSmith(@Nullable String trimPattern, int amount) {
        if (amount <= 0) return;
        totalSmiths += amount;
        if (trimPattern != null) {
            smithTrims.add(trimPattern);
        }
    }

    public void recordDuration(String condition, long seconds) {
        if (seconds <= 0) return;
        durationConditions.merge(condition, seconds, Long::sum);
    }

    public void recordInventory(String requirementKey) {
        completedInventoryKeys.add(requirementKey);
    }

    public void recordTradeSpend(Material currency, int amount) {
        if (amount <= 0) return;
        tradeSpent.merge(currency, (long) amount, Long::sum);
        totalTradeSpent += amount;
    }

    public void recordTnt(int amount) {
        if (amount <= 0) return;
        tntDetonated += amount;
    }

    public void recordEnchant(int amount) {
        if (amount <= 0) return;
        enchantsCompleted += amount;
    }

    public void recordPotionBrew(int amount) {
        if (amount <= 0) return;
        potionsBrewed += amount;
    }

    public void recordXp(int amount) {
        if (amount <= 0) return;
        xpGained += amount;
    }

    // --- Query methods ---

    public int getBlockBreaks(@Nullable Material material, @Nullable Collection<Material> materials, @Nullable String tool, boolean silkTouch, @Nullable String effect) {
        if (silkTouch && material != null) {
            return silkTouchBlocksBroken.getOrDefault(material, 0L).intValue();
        }
        if (effect != null && material != null) {
            return effectBlocksBroken.getOrDefault(effect.toLowerCase() + ":" + material.name(), 0L).intValue();
        }
        if ("sword".equalsIgnoreCase(tool) && material != null) {
            return swordBlocksBroken.getOrDefault(material, 0L).intValue();
        }
        if ("shears".equalsIgnoreCase(tool)) {
            return (int) shearsLeavesBroken;
        }
        if (material != null) {
            return blocksBroken.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += blocksBroken.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) totalBlocksBroken;
    }

    public int getBlockPlaces(@Nullable Material material, @Nullable Collection<Material> materials, @Nullable Integer x, @Nullable Integer y, @Nullable Integer z) {
        if (material != null && x != null && y != null && z != null) {
            return blockPlaceLocations.contains(material.name() + ":" + x + "," + y + "," + z) ? 1 : 0;
        }
        if (material != null) {
            return blocksPlaced.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += blocksPlaced.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) totalBlocksPlaced;
    }

    public int getKills(@Nullable EntityType entity, @Nullable Material weapon, boolean bareHands) {
        if (bareHands) {
            if (entity != null) {
                return bareHandsKills.getOrDefault(entity, 0L).intValue();
            }
            return (int) totalBareHandsKills;
        }
        if (weapon != null) {
            if (entity != null) {
                return entityWeaponKills.getOrDefault(entity.name() + ":" + weapon.name(), 0L).intValue();
            }
            return weaponKills.getOrDefault(weapon, 0L).intValue();
        }
        if (entity != null) {
            return entityKills.getOrDefault(entity, 0L).intValue();
        }
        return (int) totalEntityKills;
    }

    public int getCrafted(@Nullable Material material, @Nullable Collection<Material> materials, boolean distinct) {
        if (material != null) {
            return itemsCrafted.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            if (distinct) {
                int count = 0;
                for (Material mat : materials) {
                    if (itemsCrafted.getOrDefault(mat, 0L) > 0) {
                        count++;
                    }
                }
                return count;
            }
            int sum = 0;
            for (Material mat : materials) {
                sum += itemsCrafted.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) totalItemsCrafted;
    }

    public int getFishCatches(@Nullable Material material, @Nullable Collection<Material> materials, boolean waterCatch) {
        if (material != null) {
            return fishCaught.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += fishCaught.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) (waterCatch ? waterFishCaught : totalFishCaught);
    }

    public int getBreeds(@Nullable EntityType entity) {
        if (entity != null) {
            return breeds.getOrDefault(entity, 0L).intValue();
        }
        return (int) totalBreeds;
    }

    public int getShears(EntityType entity, @Nullable String variant) {
        if (variant != null) {
            return variantShears.getOrDefault(entity.name() + ":" + variant, 0L).intValue();
        }
        return shears.getOrDefault(entity, 0L).intValue();
    }

    public int getBucketEntities(EntityType entity, boolean distinctVariants) {
        if (distinctVariants) {
            final String prefix = entity.name() + ":";
            return (int) bucketVariants.stream().filter(v -> v.startsWith(prefix)).count();
        }
        return bucketEntities.getOrDefault(entity, 0L).intValue();
    }

    public int getConsumed(@Nullable Material material, boolean distinctFoods) {
        if (distinctFoods) {
            return distinctFoodsConsumed.size();
        }
        if (material != null) {
            return itemsConsumed.getOrDefault(material, 0L).intValue();
        }
        return (int) totalItemsConsumed;
    }

    public long getDistance(@Nullable EntityType vehicle, @Nullable Boolean swimming, @Nullable Boolean onIce, boolean continuous) {
        if (vehicle != null) {
            return continuous
                    ? vehicleDistanceContinuous.getOrDefault(vehicle, 0L)
                    : vehicleDistance.getOrDefault(vehicle, 0L);
        }
        if (Boolean.TRUE.equals(swimming)) {
            return swimmingDistance;
        }
        if (Boolean.TRUE.equals(onIce)) {
            return iceDistance;
        }
        return 0L;
    }

    public int getDamage(DamageCause cause, boolean halfHeart) {
        if (halfHeart) {
            return damageHalfHeart.getOrDefault(cause, 0L).intValue();
        }
        return 0;
    }

    public int getMountDeaths(EntityType entity, DamageCause cause) {
        return mountDeaths.getOrDefault(entity.name() + ":" + cause.name(), 0L).intValue();
    }

    public int getItemBreaks(@Nullable Material material, @Nullable Collection<Material> materials) {
        if (material != null) {
            return itemsBroken.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += itemsBroken.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) totalItemsBroken;
    }

    public int getEntityBuilds(EntityType entity) {
        return entityBuilds.getOrDefault(entity, 0L).intValue();
    }

    public int getFertilizes(@Nullable String regionId) {
        if (regionId != null) {
            return regionFertilizes.getOrDefault(regionId, 0L).intValue();
        }
        return (int) totalFertilizes;
    }

    public int getSmiths(boolean distinctTrims) {
        if (distinctTrims) {
            return smithTrims.size();
        }
        return (int) totalSmiths;
    }

    public long getDuration(String condition) {
        return durationConditions.getOrDefault(condition, 0L);
    }

    public boolean hasCompletedInventory(String requirementKey) {
        return completedInventoryKeys.contains(requirementKey);
    }

    public int getTradeSpent(@Nullable Material material, @Nullable Collection<Material> materials) {
        if (material != null) {
            return tradeSpent.getOrDefault(material, 0L).intValue();
        }
        if (materials != null && !materials.isEmpty()) {
            int sum = 0;
            for (Material mat : materials) {
                sum += tradeSpent.getOrDefault(mat, 0L).intValue();
            }
            return sum;
        }
        return (int) totalTradeSpent;
    }

    public int getTntDetonated() {
        return (int) tntDetonated;
    }

    public int getEnchants() {
        return (int) enchantsCompleted;
    }

    public int getPotionsBrewed() {
        return (int) potionsBrewed;
    }

    public int getXpGained() {
        return (int) xpGained;
    }
}
