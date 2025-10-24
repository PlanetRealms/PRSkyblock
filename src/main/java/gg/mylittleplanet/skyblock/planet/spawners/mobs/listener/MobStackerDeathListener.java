package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.MobStackKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv.EntityDropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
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

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        // fired when /kill is used
        if (event.getDamageSource().getDamageType().equals(DamageType.GENERIC_KILL)) return;

        final LivingEntity entity = event.getEntity();
        final int stackedMobs = MobStackerManager.getStackedMobs(entity);

        if (stackedMobs == 1) return;

        final EntityType entityType = entity.getType();
        final World world = entity.getWorld();
        final PlanetInstance instance = INSTANCE.getPlanetManager().getInstanceFromWorld(world.getName());
        if (instance == null) return;

        final Location location = event.getEntity().getLocation();

        final Player possibleKiller = event.getEntity().getKiller();
        final MLPPlayer possibleMlpKiller = possibleKiller == null
                ? null
                : INSTANCE.getPlayerManager().getFromCache(possibleKiller.getUniqueId());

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
            drops.addAll(event.getDrops());
        }

        boolean dropsHandled = false;
        if (possibleMlpKiller != null) {
            final PlayerPetInstance petInstance = possibleMlpKiller.getSpawnedPet();
            if (petInstance != null) {
                final var dropsToInvContext = new EntityDropToInvAbilityContext(petInstance, entity, drops);
                // if not executed we need to drop the custom drops ourselves
                // FIXME needs to work for unstacked mob as well
                if (!PetSkinAbilities.ENTITY_DROP_TO_INV.handle(dropsToInvContext).isEmpty())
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
}
