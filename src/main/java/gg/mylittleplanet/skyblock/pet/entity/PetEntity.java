package gg.mylittleplanet.skyblock.pet.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEntity {

    public static @NotNull Mob spawnNew(@NotNull Player owner) {
        final Location location = getLocation(owner);
        final Pig pig = location.getWorld().spawn(location, Pig.class, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);
            entity.setCollidable(false);
        });

        return pig;
    }

    // FIXME change
    // spawn the pet in the direction the player is facing
    private static Location getLocation(@NotNull Player owner) {
        final Location loc = owner.getLocation().clone();
//        loc.add(loc.getDirection().multiply(3));
//        loc.setYaw(loc.getYaw() + 180);
        return loc;
    }
}
