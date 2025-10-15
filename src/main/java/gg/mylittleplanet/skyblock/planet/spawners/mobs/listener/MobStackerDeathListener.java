package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.MobStackKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.KillStackedAbilityContext;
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

import java.util.Arrays;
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
                System.out.println("KILLS BEFORE ABILITY: " + killEvent.getNewStack());
                PetSkinAbilities.KILL_STACKED.handle(context);
                killEvent.setNewStack(Math.max(1, killEvent.getNewStack() - context.getMobsToKill()));
                System.out.println("KILLS AFTER ABILITY: " + killEvent.getNewStack());
            }
        }


        final int newStack = killEvent.getNewStack();

        final Optional<LivingEntity> optionalNearby = Arrays.stream(location.getChunk().getEntities())
                .filter(nearby -> nearby.getType() == entityType)
                .map(nearby -> (LivingEntity)nearby)
                .filter(nearby -> MobStackerManager.getStackedMobs(nearby) > 1)
                .findAny();
        if (optionalNearby.isPresent()) {
            // FIXME custom event
            // FIXME modify amount to reduce the stack by

            final LivingEntity merge = optionalNearby.get();
            final int stack = Math.toIntExact(Math.min(
                    instance.getMaxMobStack(entityType),
                    MobStackerManager.getStackedMobs(merge) + newStack
            ));

            System.out.println("STACKED: " + MobStackerManager.getStackedMobs(merge));
            System.out.println("NEW STACK: " + newStack);
            System.out.println("SET STACKED MOBS ON MERGE: " + stack);
            MobStackerManager.setStackedMobs(merge, stack);
            return;
        }

        event.getDrops().forEach(itemStack -> world.dropItemNaturally(location,  itemStack));

        final ExperienceOrb orb = world.spawn(location, ExperienceOrb.class);
        orb.setExperience(event.getDroppedExp());

        System.out.println("SET STACKED MOBS: " + newStack);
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
