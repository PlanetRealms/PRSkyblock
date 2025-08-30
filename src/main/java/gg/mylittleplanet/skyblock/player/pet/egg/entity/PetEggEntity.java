package gg.mylittleplanet.skyblock.player.pet.egg.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

// FIXME handle it so players cannot break block below pet egg and also
//   cannot place it in air or on non-solid blocks
@UtilityClass
public class PetEggEntity {

    public static @NotNull Mob spawnNew(@NotNull Location location) {
        return location.getWorld().spawn(location, Pig.class, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
            entity.setAI(false);
            entity.setAgeLock(true);
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);
            entity.setCollidable(false);
            entity.setRemoveWhenFarAway(false);
            entity.setGravity(false);
        });
    }
}