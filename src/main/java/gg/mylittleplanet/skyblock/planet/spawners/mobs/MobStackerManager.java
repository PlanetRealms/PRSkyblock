package gg.mylittleplanet.skyblock.planet.spawners.mobs;

import gg.mylittleplanet.commons.utils.ColorUtils;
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

    public static void setStackedMobs(@NotNull Entity entity, int stack) {
        MobStackerPDC.INSTANCE.set(entity, stack);
        setEntityName(entity, stack);
    }

    public static void decreaseMobStacking(@NotNull LivingEntity entity) {
        int currentMobs = getStackedMobs(entity);
        currentMobs--;

        if (currentMobs == 1) {
            MobStackerPDC.INSTANCE.remove(entity);
            entity.customName(null);
            return;
        }

        MobStackerPDC.INSTANCE.set(entity, currentMobs);
        setEntityName(entity, currentMobs);
    }

    private static void setEntityName(Entity entity, int stack) {
        entity.customName(ColorUtils.color("<yellow><mob> <gold><amount>x", // FIXME make this configurable
                Placeholder.parsed("mob", WordUtils.capitalizeFully(entity.getType().name().replace("_"," "))),
                Placeholder.parsed("amount", stack + ""))
        );
    }

    public static int getStackedMobs(@NotNull LivingEntity entity) {
        final IPDCKey key = MobStackerPDC.INSTANCE;
        if (!key.has(entity)) return 1;

        return key.getInt(entity);
    }
}
