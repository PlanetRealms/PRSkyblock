package gg.mylittleplanet.skyblock.meteor;

import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.skyblock.meteor.type.MeteorType;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@AllArgsConstructor
@Getter
@Setter
public class Meteor {

    private final @NotNull UUID meteorId;
    private final @NotNull World world;
    private final @NotNull MeteorType meteorType;
    private final @NotNull List<@NotNull MeteorBlockData> blockData;
    private int secondsLeft;
    private int luckyBlocksLeft;

    public void tick() {
        this.secondsLeft--;
    }

    public void rollback() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            for (MeteorBlockData data : this.blockData) {
                final Block block = this.world.getBlockAt(data.x(), data.y(), data.z());
                block.setType(data.material());
            }
        }));
    }

    public static @NotNull Meteor createMeteor(@NotNull Location center, @NotNull MeteorType meteorType) {
        final UUID uuid = INSTANCE.getMeteorManager().getUnusedRandomId();

        final World world = center.getWorld();

        world.createExplosion(center, 3, false, false);

        final int centerX = center.getBlockX();
        final int centerY = center.getBlockY();
        final int centerZ = center.getBlockZ();

        final RandomCollection<Material> randomCollection = meteorType.randomBlocks();
        final int radius = meteorType.size();
        final double squaredRadius = radius * radius;

        final List<MeteorBlockData> blockData = new ArrayList<>();

        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int y = centerY - radius; y <= centerY + radius; y++) {
                for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                    // Calculate distance from the center
                    final Block block = world.getBlockAt(x, y, z);
                    final double distance = block.getLocation().distanceSquared(center);
                    if (distance > squaredRadius) continue;

                    blockData.add(new MeteorBlockData(x, y, z, block.getType()));
                    block.setType(randomCollection.next());

                    final CustomBlockData customBlockData = new CustomBlockData(block, INSTANCE);
                    customBlockData.set(MeteorPDC.ID.getNamespace(), DataType.UUID, uuid);
                }
            }
        }

        final int luckyBlocksLeft = ThreadLocalRandom.current().nextInt(meteorType.minLuckyBlocks(), meteorType.maxLuckyBlocks() + 1);
        final int duration = meteorType.duration();

        return new Meteor(uuid, world, meteorType, blockData, luckyBlocksLeft, duration);
    }

    record MeteorBlockData(int x, int y, int z, @NotNull Material material) {}
}
