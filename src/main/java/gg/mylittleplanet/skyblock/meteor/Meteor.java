package gg.mylittleplanet.skyblock.meteor;

import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.skyblock.meteor.type.MeteorType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.util.*;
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
    private final @NotNull BoundingBox boundingBox;
    private final @NotNull Map<@NotNull UUID, @NotNull Integer> blocksMined = new HashMap<>();
    private int secondsLeft;
    private int luckyBlocksLeft;

    public void tick() {
        this.secondsLeft--;
    }

    public void endEvent() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            for (MeteorBlockData data : this.blockData) {
                final Block block = this.world.getBlockAt(data.x(), data.y(), data.z());
                block.setType(data.material());
            }

            for (Player player : this.world.getPlayers()) {
                if (!this.boundingBox.contains(player.getLocation().toVector())) continue;

                player.sendMessage(ColorUtils.color(MLPMessages.TELEPORTED_NETHER_SPAWN_SAFETY.get()));
                player.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                INSTANCE.getSounds().get("player-nether-tp").play(player);
            }

            this.blocksMined.entrySet().stream()
                    .sorted(Map.Entry.comparingByValue(Collections.reverseOrder()))
                    .limit(MeteorConfig.REWARD_TOP_PLAYERS_AMOUNT.get())
                    .forEach(entry -> {
                        final UUID playerId = entry.getKey();
                        final Player player = Bukkit.getPlayer(playerId);
                        if (player == null) {
                            final DeferredMessage deferredMessage = new DeferredMessage(
                                    new ObjectId(),
                                    playerId,
                                    "",
                                    null,
                                    null,
                                    "player_meteor_reward",
                                    Map.of(
                                            "playerId", playerId.toString()
                                    )
                            );
                            INSTANCE.getPlayerDeferredMessagesManager().addValue(playerId, deferredMessage, true);
                            return;
                        }

                        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().get(player);
                        final int amount = entry.getValue();

                        INSTANCE.getCustomActionManager().runAction(
                                new PlayerActionContext(mlpPlayer),
                                MeteorConfig.REWARD_ACTIONS.get(),
                                Map.of(
                                        "<mined_blocks>", amount + ""
                                )
                        );
                    });
        }));
    }

    public void addBlockMined(@NotNull Player player) {
        this.blocksMined.merge(player.getUniqueId(), 1, Integer::sum);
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

        final int lowX = centerX - radius;
        final int highX = centerX + radius;

        final int lowY = centerY - radius;
        final int highY = centerY + radius;

        final int lowZ = centerZ - radius;
        final int highZ = centerZ + radius;

        for (int x = lowX; x <= highX; x++) {
            for (int y = lowY; y <= highY; y++) {
                for (int z = lowZ; z <= highZ; z++) {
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

        final BoundingBox box = new BoundingBox(lowX, lowY, lowZ, highX, highY, highZ);

        final int luckyBlocksLeft = ThreadLocalRandom.current().nextInt(meteorType.minLuckyBlocks(), meteorType.maxLuckyBlocks() + 1);
        final int duration = meteorType.duration();

        return new Meteor(uuid, world, meteorType, blockData, box, luckyBlocksLeft, duration);
    }

    record MeteorBlockData(int x, int y, int z, @NotNull Material material) {}
}
