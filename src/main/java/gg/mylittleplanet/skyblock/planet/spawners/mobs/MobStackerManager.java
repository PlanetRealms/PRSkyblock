package gg.mylittleplanet.skyblock.planet.spawners.mobs;

import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class MobStackerManager {

    public static void spawnStackedMob(@NotNull EntityType entityType, @NotNull Location location, int stack) {
        location.getWorld().spawnEntity(
                location,
                entityType,
                CreatureSpawnEvent.SpawnReason.SPAWNER,
                entity -> {
                    if (stack == 1) return;

                    MobStackerPDC.INSTANCE.set(entity, stack);
                    setEntityName(entity, stack);
                }
        );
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
        entity.customName(ColorUtils.color("<yellow><mob> <gold><amount>x", // TODO make this configurable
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
