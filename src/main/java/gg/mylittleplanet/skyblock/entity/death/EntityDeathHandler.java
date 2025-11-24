package gg.mylittleplanet.skyblock.entity.death;

import gg.mylittleplanet.skyblock.ability.impl.drop_head.DropHeadAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import gg.mylittleplanet.skyblock.entity.NMSEntity;
import gg.mylittleplanet.skyblock.loot.event.StackableMobLootDropEvent;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.StackableMobKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.enchantment.bonus.EnchantmentBonuses.AppliedEnchantmentBonus;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities.REGISTRY;

@UtilityClass
public class EntityDeathHandler {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    public static void handleEntityDeath(@NotNull EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final int stackedMobs = MobStackerManager.getStackedMobs(entity);

        final EntityType entityType = entity.getType();
        final World world = entity.getWorld();
        final @Nullable PlanetInstance planetInstance = PLANET_MANAGER.getInstanceFromWorld(world.getName());

        final Location location = event.getEntity().getLocation();

        final @Nullable Player killer = event.getEntity().getKiller();
        final @Nullable MLPPlayer mlpKiller = killer == null
                ? null
                : PLAYER_MANAGER.getFromCache(killer.getUniqueId());

        final StackableMobKillEvent killEvent = new StackableMobKillEvent(mlpKiller, entity, stackedMobs, stackedMobs - 1);
        if (!killEvent.callEvent()) {
            event.setCancelled(true);
            return;
        }

        if (mlpKiller != null) {
            final PlayerPetInstance petInstance = mlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var context = new KillStackedAbilityExecutionContext(killEvent);
                REGISTRY.KILL_STACKED.handle(new PetAbilityExecution(context, petInstance));
                killEvent.setNewStack(killEvent.getNewStack() - context.getMobsToKill());

                final var headContext = new DropHeadAbilityExecutionContext(entity);
                REGISTRY.DROP_HEAD.handle(new PetAbilityExecution(headContext, petInstance));
            }
        }

        final int oldStack = killEvent.getPreviousStack();
        final int newStack = killEvent.getNewStack();
        final int mobsToDrop = oldStack - Math.max(0, newStack);
        final boolean shouldStack = newStack >= 1;

        // stacked mobs work only on planet. Same for spawners
        if (shouldStack && planetInstance != null) {
            final Optional<LivingEntity> optionalNearby = Arrays.stream(location.getChunk().getEntities())
                    .filter(nearby -> nearby.getType() == entityType)
                    .map(nearby -> (LivingEntity) nearby)
                    .filter(nearby -> MobStackerManager.getStackedMobs(nearby) > 1)
                    .findAny();
            if (optionalNearby.isPresent()) {
                final LivingEntity merge = optionalNearby.get();
                final int stack = Math.toIntExact(Math.min(
                        planetInstance.getMaxMobStack(entityType),
                        MobStackerManager.getStackedMobs(merge) + newStack
                ));

                MobStackerManager.setStackedMobs(merge, stack);
            }
        }

        final List<ItemStack> drops = new ArrayList<>();

        @Nullable AppliedEnchantmentBonus bonus = null;

        int lootLoops = mobsToDrop;
        if (mlpKiller != null) {
            final ItemStack weapon = killer.getInventory().getItemInMainHand();
            bonus = mlpKiller.getAttributes().getEnchantmentBonus().getValue()
                    .runWithBonus(weapon, Enchantment.LOOTING);

            final PlayerPetInstance petInstance = mlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var context = new MultiLootAbilityExecutionContext(
                        MultiLootAbility.LootType.ENTITY_KILL,
                        1
                );
                REGISTRY.MULTI_LOOT.handle(new PetAbilityExecution(context, petInstance));
                lootLoops *= context.getNewLootLoops();
            }
        }

        // using NMS to calculate exp to drop per mob (loot loop cause of multipliers) with the internal randomness
        final int expToDrop = IntStream.range(0, lootLoops)
                .map(i -> NMSEntity.getExpToDrop(entity, event.getDamageSource().getCausingEntity()))
                .sum();

        for (int i = 0; i < lootLoops; i++) {
            // we need to use this NMS garbage because otherwise the drops will be the same every time,
            // but we want to simulate multiple mob deaths with random drops
            final List<ItemStack> loopDrops = NMSEntity.getDrops(entity, event.getDamageSource());
            if (mlpKiller != null) {
                new StackableMobLootDropEvent(mlpKiller, loopDrops, entity).callEvent();
            }
            drops.addAll(loopDrops);
        }

        if (bonus != null)
            bonus.remove();

        boolean dropsHandled = false;
        if (mlpKiller != null) {
            final PlayerPetInstance petInstance = mlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var smeltContext = new SmeltAbilityExecutionContext(
                        SmeltAbility.DropType.ENTITY,
                        drops,
                        new ArrayList<>()
                );
                final var smeltExecution = new PetAbilityExecution(smeltContext, petInstance);

                if (!REGISTRY.SMELT.handle(smeltExecution).isEmpty()) {
                    drops.clear();
                    drops.addAll(smeltContext.getProcessedDrops());
                }

                final var dropsToInvContext = new DropToInvAbilityExecutionContext(
                        mlpKiller,
                        DropToInvAbility.Type.ENTITY,
                        entity.getLocation(),
                        drops
                );
                final var dropsToInvExecution = new PetAbilityExecution(dropsToInvContext, petInstance);

                // if not executed we need to drop the custom drops ourselves
                // is handled for unstacked mobs in a separate listener
                if (!REGISTRY.DROP_TO_INV.handle(dropsToInvExecution).isEmpty())
                    dropsHandled = true;
            }
        }

        if (shouldStack) {
            MobStackerManager.setStackedMobs(entity, newStack);

            if (event.shouldPlayDeathSound())
                location.getWorld().playSound(
                        location,
                        event.getDeathSound(),
                        event.getDeathSoundVolume(),
                        event.getDeathSoundPitch()
                );

            if (!dropsHandled)
                drops.forEach(drop -> location.getWorld().dropItemNaturally(location, drop));

            event.setCancelled(true);
        } else {
            if (!dropsHandled) {
                event.getDrops().clear();
                event.getDrops().addAll(drops);
            }
        }

        // Automatically give exp to killer instead of dropping it on ground
        event.setDroppedExp(0);
        if (killer != null)
            killer.giveExp(expToDrop, true);
    }
}
