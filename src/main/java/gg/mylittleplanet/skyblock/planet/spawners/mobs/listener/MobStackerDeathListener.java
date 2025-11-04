package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.loot.nms.MobDrops;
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
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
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
                return;
            }
        }

        final List<ItemStack> drops = new ArrayList<>();
        final int expToDrop = event.getDroppedExp() * mobsToDrop;

        for (int i = 0; i < mobsToDrop; i++) {
            // FIXME need to move this to normal kill event as well
            //   SO CREATE SOMETHING MORE UNIVERSAL FOR THIS!
            // FIXME will need to do the same logic for fortune for blocks too
            int savedLootingLevel = -1;
            if (possibleMlpKiller != null) {
                final int lootingLevel = possibleMlpKiller.getAttributes().getEnchantmentBonus().getValue()
                        .getBonus(Enchantment.LOOTING)
                        .getFinalAmount();
                if (lootingLevel > 0) {
                    final ItemStack weapon = possibleKiller.getInventory().getItemInMainHand();
                    final int currentLevel = weapon.getEnchantmentLevel(Enchantment.LOOTING);
                    weapon.editMeta(meta ->
                        meta.addEnchant(Enchantment.LOOTING, currentLevel + lootingLevel, true)
                    );
                    savedLootingLevel = currentLevel;
                }
            }
            drops.addAll(MobDrops.getMobDrops(entity, event.getDamageSource()));
            if (savedLootingLevel != -1) {
                final ItemStack weapon = possibleKiller.getInventory().getItemInMainHand();
                final int finalSavedLootingLevel = savedLootingLevel;
                weapon.editMeta(meta -> {
                    if (finalSavedLootingLevel == 0) {
                        meta.removeEnchant(Enchantment.LOOTING);
                    } else {
                        meta.addEnchant(Enchantment.LOOTING, finalSavedLootingLevel, true);
                    }
                });
            }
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

        if (shouldStack) {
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
    }

}
