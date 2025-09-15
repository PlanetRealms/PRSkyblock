package gg.mylittleplanet.skyblock.planet.spawners.mobs.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

@MLPListener
public class MobStackerDeathListener implements Listener {

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final int stackedMobs = MobStackerManager.getStackedMobs(entity);

        if (stackedMobs == 1) return;

        final World world = entity.getWorld();
        final Location location = event.getEntity().getLocation();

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
