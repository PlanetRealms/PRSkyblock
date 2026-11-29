package com.planetrealms.skyblock.planet.activity;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.activity.context.*;
import com.planetrealms.skyblock.planet.activity.tracker.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Cohesive activity data model for planets.
 * Organizes tracked statistics into domain trackers without raw concatenated strings.
 */
@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class PlanetActivityData {
    private BlockActivityTracker blocks = new BlockActivityTracker();
    private EntityActivityTracker entities = new EntityActivityTracker();
    private ItemActivityTracker items = new ItemActivityTracker();
    private TravelActivityTracker travel = new TravelActivityTracker();
    private MiscActivityTracker misc = new MiscActivityTracker();

    public PlanetActivityData(PlanetActivityData other) {
        this.blocks = other.blocks.copy();
        this.entities = other.entities.copy();
        this.items = other.items.copy();
        this.travel = other.travel.copy();
        this.misc = other.misc.copy();
    }

    public PlanetActivityData copy() {
        return new PlanetActivityData(this);
    }

    public void record(PlanetActivityContext context) {
        switch (context) {
            case BlockBreakActivityContext ctx -> blocks.recordBreak(ctx.material(), ctx.tool(), ctx.silkTouch(), ctx.effect(), ctx.amount());
            case BlockPlaceActivityContext ctx -> blocks.recordPlace(ctx.material(), ctx.location(), ctx.amount());
            case EntityKillActivityContext ctx -> entities.recordKill(ctx.entityType(), ctx.weapon(), ctx.bareHands(), ctx.amount());
            case BreedActivityContext ctx -> entities.recordBreed(ctx.entityType(), ctx.amount());
            case ShearActivityContext ctx -> entities.recordShear(ctx.entityType(), ctx.variant(), ctx.amount());
            case BucketEntityActivityContext ctx -> entities.recordBucket(ctx.entityType(), ctx.variant(), ctx.amount());
            case EntityBuildActivityContext ctx -> entities.recordBuild(ctx.entityType(), ctx.amount());
            case MountDeathActivityContext ctx -> entities.recordMountDeath(ctx.entityType(), ctx.damageCause(), ctx.amount());
            case CraftActivityContext ctx -> items.recordCraft(ctx.material(), ctx.amount());
            case ConsumeActivityContext ctx -> items.recordConsume(ctx.material(), ctx.amount());
            case ItemBreakActivityContext ctx -> items.recordBreak(ctx.material(), ctx.amount());
            case TradeSpendActivityContext ctx -> items.recordTradeSpend(ctx.currency(), ctx.amount());
            case FishCatchActivityContext ctx -> items.recordFishCatch(ctx.caughtMaterial(), ctx.waterCatch(), ctx.amount());
            case DistanceActivityContext ctx -> travel.recordDistance(ctx.vehicle(), ctx.swimming(), ctx.onIce(), ctx.continuous(), ctx.distance());
            case PlayerDamageActivityContext ctx -> misc.recordDamage(ctx.damageCause(), ctx.halfHeart(), ctx.amount());
            case FertilizeActivityContext ctx -> misc.recordFertilize(ctx.regionId(), ctx.amount());
            case SmithActivityContext ctx -> misc.recordSmith(ctx.trimPattern(), ctx.amount());
            case DurationActivityContext ctx -> misc.recordDuration(ctx.condition(), ctx.seconds());
            case InventoryActivityContext ctx -> misc.recordInventory(ctx.requirementKey());
            case TntDetonateActivityContext ctx -> misc.recordTnt(ctx.amount());
            case EnchantActivityContext ctx -> misc.recordEnchant(ctx.amount());
            case PotionBrewActivityContext ctx -> misc.recordPotionBrew(ctx.amount());
            case XpGainActivityContext ctx -> misc.recordXp(ctx.amount());
            default -> {}
        }
    }

    public int getBlockBreaks(@Nullable Material material,
                              @Nullable Collection<Material> materials,
                              @Nullable String tool,
                              boolean silkTouch,
                              @Nullable String effect) {
        return blocks.getBlockBreaks(material, materials, tool, silkTouch, effect);
    }

    public int getBlockPlaces(@Nullable Material material,
                              @Nullable Collection<Material> materials,
                              @Nullable Integer x,
                              @Nullable Integer y,
                              @Nullable Integer z) {
        return blocks.getBlockPlaces(material, materials, x, y, z);
    }

    public int getKills(@Nullable EntityType entity, @Nullable Material weapon, boolean bareHands) {
        return entities.getKills(entity, weapon, bareHands);
    }

    public int getCrafted(@Nullable Material material, @Nullable Collection<Material> materials, boolean distinct) {
        return items.getCrafted(material, materials, distinct);
    }

    public int getFishCatches(@Nullable Material material, @Nullable Collection<Material> materials, boolean waterCatch) {
        return items.getFishCatches(material, materials, waterCatch);
    }

    public int getBreeds(@Nullable EntityType entity) {
        return entities.getBreeds(entity);
    }

    public int getShears(EntityType entity, @Nullable String variant) {
        return entities.getShears(entity, variant);
    }

    public int getBucketEntities(EntityType entity, boolean distinctVariants) {
        return entities.getBucketEntities(entity, distinctVariants);
    }

    public int getConsumed(@Nullable Material material, boolean distinctFoods) {
        return items.getConsumed(material, distinctFoods);
    }

    public long getDistance(@Nullable EntityType vehicle,
                            @Nullable Boolean swimming,
                            @Nullable Boolean onIce,
                            boolean continuous) {
        return travel.getDistance(vehicle, swimming, onIce, continuous);
    }

    public int getDamage(DamageCause cause, boolean halfHeart) {
        return misc.getDamage(cause, halfHeart);
    }

    public int getMountDeaths(EntityType entity, DamageCause cause) {
        return entities.getMountDeaths(entity, cause);
    }

    public int getItemBreaks(@Nullable Material material, @Nullable Collection<Material> materials) {
        return items.getItemBreaks(material, materials);
    }

    public int getEntityBuilds(EntityType entity) {
        return entities.getEntityBuilds(entity);
    }

    public int getFertilizes(@Nullable String regionId) {
        return misc.getFertilizes(regionId);
    }

    public int getSmiths(boolean distinctTrims) {
        return misc.getSmiths(distinctTrims);
    }

    public long getDuration(String condition) {
        return misc.getDuration(condition);
    }

    public boolean hasCompletedInventory(String requirementKey) {
        return misc.hasCompletedInventory(requirementKey);
    }

    public int getTradeSpent(@Nullable Material material, @Nullable Collection<Material> materials) {
        return items.getTradeSpent(material, materials);
    }

    public int getTntDetonated() {
        return misc.getTntDetonated();
    }

    public int getEnchants() {
        return misc.getEnchants();
    }

    public int getPotionsBrewed() {
        return misc.getPotionsBrewed();
    }

    public int getXpGained() {
        return (int) misc.getXpGained();
    }
}
