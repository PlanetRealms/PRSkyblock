package gg.mylittleplanet.skyblock.pet.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEntity {

    public static @NotNull Mob spawnNew(@NotNull Location location) {
        final Pig pig = location.getWorld().spawn(location, Pig.class, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);
            entity.setCollidable(false);
        });

        return pig;
    }
}
