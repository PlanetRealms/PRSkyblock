package gg.mylittleplanet.skyblock.planet.mobs;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.planet.spawners.config.SpawnerConfig;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;

@UtilityClass
public class MobStackerManager {

    /**
     * Spawn a stacked mob.
     * @param entityType Entity type
     * @param nearbyEntities Nearby entities, used for merging.
     * @param location Location to spawn this mob
     * @param stack Amount of stacked entities
     * @implNote This does not guarantee a mob spawn! If there's nearby entities in the supplied collection, it'll try to merge instead.
     */
    public static void spawnStackedMob(@NotNull EntityType entityType,
                                       @NotNull Collection<@NotNull LivingEntity> nearbyEntities,
                                       @NotNull Location location,
                                       int stack) {
        if (nearbyEntities.isEmpty()) {
            location.getWorld().spawnEntity(
                    location,
                    entityType,
                    CreatureSpawnEvent.SpawnReason.SPAWNER,
                    entity -> {
                        if (stack == 1) return;

                        setStackedMobs(entity, stack);
                    }
            );
            return;
        }

        final LivingEntity nearby = nearbyEntities.stream().findAny().get();
        final int currentStack = getStackedMobs(nearby) + stack;

        setStackedMobs(nearby, currentStack);
    }

    /**
     * Set the amount of stacked mobs in an entity. If stack is less than or equal to 1, it'll remove the PDC data and custom name.
     * @param entity Entity to set stacked mobs for
     * @param stack Amount of stacked mobs
     */
    public static void setStackedMobs(@NotNull Entity entity, int stack) {
        if (stack <= 1) {
            MobStackerPDC.INSTANCE.remove(entity);
            entity.customName(null);
            return;
        }

        MobStackerPDC.INSTANCE.set(entity, stack);
        setEntityName(entity, stack);
    }

    private static void setEntityName(Entity entity, int stack) {
        entity.customName(ColorUtils.color(
                SpawnerConfig.STACKED_MOB_NAME.get(),
                Placeholder.parsed("mob", WordUtils.capitalizeFully(entity.getType().name().replace("_"," "))),
                Placeholder.parsed("amount", stack + ""))
        );
    }

    /**
     * Get the amount of stacked mobs.
     * @param entity Entity to check
     * @return Stacked entities, or 1 if there's none.
     */
    public static int getStackedMobs(@NotNull LivingEntity entity) {
        final IPDCKey key = MobStackerPDC.INSTANCE;
        if (!key.has(entity)) return 1;

        return key.getInt(entity);
    }
}
