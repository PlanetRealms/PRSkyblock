package gg.mylittleplanet.skyblock.meteor.type;

import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.FallingBlock;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public record MeteorType(@NotNull String type,
                         int size,
                         double weight,
                         int duration,
                         int minLuckyBlocks,
                         int maxLuckyBlocks,
                         @NotNull String spawnMessage,
                         @NotNull Map<@NotNull Material, @NotNull RandomBlockData> blocks) {

    /**
     * Get a random collection of the blocks.
     * @return RandomCollection of blocks
     */
    public @NotNull RandomCollection<@NotNull Material> randomBlocks() {
        final RandomCollection<Material> randomBlocks = new RandomCollection<>();
        for (Map.Entry<Material, RandomBlockData> entry : this.blocks.entrySet())
            randomBlocks.add(entry.getValue().weight(), entry.getKey());

        return randomBlocks;
    }

    /**
     * Spawn a falling meteor.
     * @param origin Location where it should spawn
     * @implNote Always called in main thread.
     */
    public void spawnMeteorite(@NotNull Location origin) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Vector vector = this.getRandomVector();
            final RandomCollection<Material> randomBlocks = this.randomBlocks();
            final World world = origin.getWorld();

            Bukkit.broadcast(ColorUtils.color(
                    this.spawnMessage,
                    Placeholder.parsed("x", origin.getBlockX() + ""),
                    Placeholder.parsed("z", origin.getBlockZ() + "")
            ));

            for (Location location : this.generateSphere(origin, this.size, false)) {
                final BlockData blockData = Bukkit.createBlockData(randomBlocks.next());

                final FallingBlock fallingMeteor = world.spawn(location, FallingBlock.class, fallingBlock -> {
                    fallingBlock.setBlockData(blockData);
                    fallingBlock.setHurtEntities(false);
                    MeteorPDC.TYPE.set(fallingBlock, this.type);

                    if (location.getBlock().equals(origin.getBlock()))
                        MeteorPDC.ORIGIN.set(fallingBlock, true);
                });
                fallingMeteor.setVelocity(vector);
            }
        }));
    }

    private Vector getRandomVector() {
        final double speed = MeteorConfig.METEOR_SPEED.get();
        final Vector vector = new Vector();

        // borrowed from MeteoritesPro again
        vector.setX((double)(ThreadLocalRandom.current().nextInt(2000) - 1000) / 1000.0D * speed);
        vector.setY(ThreadLocalRandom.current().nextInt(3) - 2);
        vector.setZ((double)(ThreadLocalRandom.current().nextInt(2000) - 1000) / 1000.0D * speed);

        return vector;
    }

    // borrowed from MeteoritesPro
    private List<Location> generateSphere(Location centerBlock, int radius, boolean hollow) {
        final List<Location> circleBlocks = new ArrayList<>();
        final int bx = centerBlock.getBlockX();
        final int by = centerBlock.getBlockY();
        final int bz = centerBlock.getBlockZ();

        for (int x = bx - radius; x <= bx + radius; ++x) {
            for (int y = by - radius; y <= by + radius; ++y) {
                for (int z = bz - radius; z <= bz + radius; ++z) {
                    final double distance = (bx - x) * (bx - x) + (bz - z) * (bz - z) + (by - y) * (by - y);
                    if (distance < (double)(radius * radius) && (!hollow || !(distance < (double)((radius - 1) * (radius - 1))))) {
                        final Location location = new Location(centerBlock.getWorld(), x, y, z);
                        circleBlocks.add(location);
                    }
                }
            }
        }

        return circleBlocks;
    }

    public record RandomBlockData(double weight, double luckyBlockChance) {}
}
