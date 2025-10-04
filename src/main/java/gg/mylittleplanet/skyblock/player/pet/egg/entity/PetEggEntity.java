package gg.mylittleplanet.skyblock.player.pet.egg.entity;

import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEggEntity {

    public static @NotNull Mob spawnNew(@NotNull Location location) {
        return ModelEngineMob.newEntity(location.getWorld(), location, Pig.class, entity -> {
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