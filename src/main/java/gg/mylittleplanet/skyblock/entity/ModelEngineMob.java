package gg.mylittleplanet.skyblock.entity;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.entity.CancelHitEntity;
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
        CancelHitEntity.registerEntity(entity -> entity.hasMetadata("mlp_meg"));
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
        entity.setMetadata("mlp_meg", new FixedMetadataValue(MLPSkyblock.INSTANCE, true));
        return entity;
    }

    public static void unregisterEntity(@NotNull Entity entity) {
        entity.removeMetadata("mlp_meg", MLPSkyblock.INSTANCE);
    }
}
