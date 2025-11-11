package gg.mylittleplanet.skyblock.entity.death;

import gg.mylittleplanet.skyblock.entity.NMSEntity;
import gg.mylittleplanet.skyblock.loot.event.StackableMobLootDropEvent;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.StackableMobKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.enchantment.EnchantmentBonuses.AppliedEnchantmentBonus;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot.MultiLootAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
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

@UtilityClass
public class EntityDeathHandler {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    public static void handleEntityDeath(@NotNull EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final int stackedMobs = MobStackerManager.getStackedMobs(entity);

        final EntityType entityType = entity.getType();
        final World world = entity.getWorld();
        final PlanetInstance instance = PLANET_MANAGER.getInstanceFromWorld(world.getName());
        if (instance == null) return;

        final Location location = event.getEntity().getLocation();

        final Player possibleKiller = event.getEntity().getKiller();
        final MLPPlayer possibleMlpKiller = possibleKiller == null
                ? null
                : PLAYER_MANAGER.getFromCache(possibleKiller.getUniqueId());

        final StackableMobKillEvent killEvent = new StackableMobKillEvent(possibleMlpKiller, entity, stackedMobs, stackedMobs - 1);
        if (!killEvent.callEvent()) {
            event.setCancelled(true);
            return;
        }

        if (possibleMlpKiller != null) {
            final PlayerPetInstance petInstance = possibleMlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var context = new KillStackedAbilityContext(petInstance, killEvent);
                PetSkinAbilities.KILL_STACKED.handle(context);
                killEvent.setNewStack(killEvent.getNewStack() - context.getMobsToKill());
            }
        }

        final int oldStack = killEvent.getPreviousStack();
        final int newStack = killEvent.getNewStack();
        final int mobsToDrop = oldStack - Math.max(0, newStack);
        final boolean shouldStack = newStack >= 1;

        if (shouldStack) {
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
            }
        }

        final List<ItemStack> drops = new ArrayList<>();

        @Nullable AppliedEnchantmentBonus bonus = null;

        int lootLoops = mobsToDrop;
        if (possibleMlpKiller != null) {
            final ItemStack weapon = possibleKiller.getInventory().getItemInMainHand();
            bonus = possibleMlpKiller.getAttributes().getEnchantmentBonus().getValue()
                    .runWithBonus(weapon, Enchantment.LOOTING);

            final PlayerPetInstance petInstance = possibleMlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var context = new MultiLootAbilityContext(
                        petInstance,
                        MultiLootAbility.LootType.ENTITY,
                        1
                );
                PetSkinAbilities.MULTI_LOOT.handle(context);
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
            if (possibleMlpKiller != null) {
                new StackableMobLootDropEvent(possibleMlpKiller, loopDrops, entity).callEvent();
            }
            drops.addAll(loopDrops);
        }

        if (bonus != null)
            bonus.remove();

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

            final ExperienceOrb orb = world.spawn(location, ExperienceOrb.class);
            orb.setExperience(expToDrop);

            event.setCancelled(true);
        } else {
            if (!dropsHandled) {
                event.getDrops().clear();
                event.getDrops().addAll(drops);
            }

            event.setDroppedExp(expToDrop);
        }
    }
}
