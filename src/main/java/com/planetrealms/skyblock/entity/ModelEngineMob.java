package com.planetrealms.skyblock.entity;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.entity.CancelHitEntity;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

@UtilityClass
public class ModelEngineMob {

    static {
        CancelHitEntity.registerEntity(entity -> entity.hasMetadata("pr_meg"));
    }

    public <T extends Entity> @NotNull T newEntity(@NotNull World world,
                                                   @NotNull Location location,
                                                   @NotNull Class<T> clazz
    ) {
        return newEntity(world, location, clazz, entity -> {
        });
    }

    public <T extends Entity> @NotNull T newEntity(@NotNull World world,
                                                   @NotNull Location location,
                                                   @NotNull Class<T> clazz,
                                                   @NotNull Consumer<? super T> entityConsumer
    ) {
        final T entity = world.spawn(location, clazz, CreatureSpawnEvent.SpawnReason.CUSTOM, entityConsumer);
        entity.setMetadata("pr_meg", new FixedMetadataValue(PRSkyblock.INSTANCE, true));
        return entity;
    }

    public static void unregisterEntity(@NotNull Entity entity) {
        entity.removeMetadata("pr_meg", PRSkyblock.INSTANCE);
    }
}
