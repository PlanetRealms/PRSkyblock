package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.Arrays;
import java.util.Optional;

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
        final PlanetInstance instance = MLPSkyblock.INSTANCE.getPlanetManager().getInstanceFromWorld(world.getName());
        if (instance == null) return;

        final Location location = event.getEntity().getLocation();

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
                    MobStackerManager.getStackedMobs(merge) + stackedMobs - 1
            ));

            MobStackerManager.setStackedMobs(merge, stack);
            return;
        }

        event.getDrops().forEach(itemStack -> world.dropItemNaturally(location,  itemStack));

        final ExperienceOrb orb = world.spawn(location, ExperienceOrb.class);
        orb.setExperience(event.getDroppedExp());

        MobStackerManager.decreaseMobStacking(entity);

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
