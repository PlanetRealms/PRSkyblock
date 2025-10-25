package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.MobStackKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME even if I kill 10 stacked mobs and the stack has 7 it will still keep the one original entity living
@MLPListener
public class MobStackerDeathListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onDeath(EntityDeathEvent event) {
        // fired when /kill is used
        if (event.getDamageSource().getDamageType().equals(DamageType.GENERIC_KILL)) return;

        final LivingEntity entity = event.getEntity();
        final int stackedMobs = MobStackerManager.getStackedMobs(entity);

        if (stackedMobs == 1) return;

        final EntityType entityType = entity.getType();
        final World world = entity.getWorld();
        final PlanetInstance instance = planetManager.getInstanceFromWorld(world.getName());
        if (instance == null) return;

        final Location location = event.getEntity().getLocation();

        final Player possibleKiller = event.getEntity().getKiller();
        final MLPPlayer possibleMlpKiller = possibleKiller == null
                ? null
                : playerManager.getFromCache(possibleKiller.getUniqueId());

        final MobStackKillEvent killEvent = new MobStackKillEvent(possibleMlpKiller, entity, stackedMobs, stackedMobs - 1);
        if (!killEvent.callEvent()) {
            event.setCancelled(true);
            return;
        }

        if (possibleMlpKiller != null) {
            final PlayerPetInstance petInstance = possibleMlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var context = new KillStackedAbilityContext(petInstance, killEvent);
                PetSkinAbilities.KILL_STACKED.handle(context);
                killEvent.setNewStack(Math.max(1, killEvent.getNewStack() - context.getMobsToKill()));
            }
        }

        final int oldStack = killEvent.getPreviousStack();
        final int newStack = killEvent.getNewStack();
        final int mobsToDrop = oldStack - newStack;

        final Optional<LivingEntity> optionalNearby = Arrays.stream(location.getChunk().getEntities())
                .filter(nearby -> nearby.getType() == entityType)
                .map(nearby -> (LivingEntity) nearby)
                .filter(nearby -> MobStackerManager.getStackedMobs(nearby) > 1)
                .findAny();
        if (optionalNearby.isPresent()) {
            final LivingEntity merge = optionalNearby.get();
            final int stack = Math.toIntExact(Math.min(
                    instance.getMaxMobStack(entityType),
                    MobStackerManager.getStackedMobs(merge) + newStack
            ));

            MobStackerManager.setStackedMobs(merge, stack);
            return;
        }

        final List<ItemStack> drops = new ArrayList<>();
        final int expToDrop = event.getDroppedExp() * mobsToDrop;

        for (int i = 0; i < mobsToDrop; i++) {
            // we need to use this NMS garbage because otherwise the drops will be the same every time,
            // but we want to simulate multiple mob deaths with random drops
            drops.addAll(this.getMobDrops(entity, event.getDamageSource()));
        }

        boolean dropsHandled = false;
        if (possibleMlpKiller != null) {
            final PlayerPetInstance petInstance = possibleMlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var smeltContext = new SmeltAbilityContext(
                        petInstance,
                        SmeltAbility.DropType.ENTITY_DROPS,
                        drops,
                        new ArrayList<>()
                );
                if (!PetSkinAbilities.SMELT.handle(smeltContext).isEmpty()) {
                    drops.clear();
                    drops.addAll(smeltContext.getProcessedDrops());
                }

                final var dropsToInvContext = new DropToInvAbilityContext(
                        petInstance,
                        DropToInvAbility.Type.ENTITY_DROPS,
                        entity.getLocation(),
                        drops
                );
                // if not executed we need to drop the custom drops ourselves
                // is handled for unstacked mobs in a separate listener
                if (!PetSkinAbilities.DROP_TO_INV.handle(dropsToInvContext).isEmpty())
                    dropsHandled = true;
            }
        }

        if (!dropsHandled)
            drops.forEach(itemStack -> world.dropItemNaturally(location, itemStack));

        final ExperienceOrb orb = world.spawn(location, ExperienceOrb.class);
        orb.setExperience(expToDrop);

        MobStackerManager.setStackedMobs(entity, newStack);

        if (event.shouldPlayDeathSound())
            location.getWorld().playSound(
                    location,
                    event.getDeathSound(),
                    event.getDeathSoundVolume(),
                    event.getDeathSoundPitch()
            );

        event.setCancelled(true);
    }

    private List<ItemStack> getMobDrops(LivingEntity bukkitEntity, DamageSource bukkitDamageSource) {
        final net.minecraft.world.damagesource.DamageSource damageSource = this.buildFromBukkit(
                bukkitDamageSource.getDamageType(),
                bukkitDamageSource.getCausingEntity(),
                bukkitDamageSource.getDirectEntity(),
                bukkitDamageSource.getDamageLocation()
        );
        final net.minecraft.world.entity.LivingEntity entity = ((CraftLivingEntity) bukkitEntity).getHandle();
        final ServerLevel level = (ServerLevel) entity.level();

        final List<ItemStack> drops = new ArrayList<>();

        final Optional<ResourceKey<LootTable>> lootTable = entity.getLootTable();
        if (lootTable.isPresent()) {
            final LootTable lootTable1 = level.getServer().reloadableRegistries().getLootTable(lootTable.get());
            LootParams.Builder builder = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, entity)
                    .withParameter(LootContextParams.ORIGIN, entity.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());

            final boolean playerKill = entity.getLastHurtByPlayerTime() > 0;
            if (playerKill && entity.lastHurtByPlayer != null) {
                builder = builder
                        .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, entity.lastHurtByPlayer)
                        .withLuck(entity.lastHurtByPlayer.getLuck());
            }

            final LootParams lootParams = builder.create(LootContextParamSets.ENTITY);
            lootTable1.getRandomItems(
                    lootParams,
                    entity.getLootTableSeed(),
                    stack -> drops.add(CraftItemStack.asBukkitCopy(stack))
            );
        }

        return drops;

    }

    public net.minecraft.world.damagesource.DamageSource buildFromBukkit(org.bukkit.damage.DamageType damageType, Entity causingEntity, Entity directEntity, Location damageLocation) {
        final Holder<net.minecraft.world.damagesource.DamageType> holderDamageType = CraftDamageType.bukkitToMinecraftHolder(damageType);
        net.minecraft.world.entity.Entity nmsCausingEntity = null;
        if (causingEntity instanceof CraftEntity craftCausingEntity)
            nmsCausingEntity = craftCausingEntity.getHandle();

        net.minecraft.world.entity.Entity nmsDirectEntity = null;
        if (directEntity instanceof CraftEntity craftDirectEntity)
            nmsDirectEntity = craftDirectEntity.getHandle();

        final Vec3 sourcePos = damageLocation == null ? null : CraftLocation.toVec3D(damageLocation);
        return new net.minecraft.world.damagesource.DamageSource(holderDamageType, nmsDirectEntity, nmsCausingEntity, sourcePos);
    }
}
