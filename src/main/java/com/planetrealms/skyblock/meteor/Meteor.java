package com.planetrealms.skyblock.meteor;

import com.planetrealms.commons.random.RandomCollection;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.customblockdata.CustomBlockData;
import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.meteor.config.MeteorConfig;
import com.planetrealms.skyblock.meteor.pdc.MeteorPDC;
import com.planetrealms.skyblock.meteor.type.MeteorType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessage;
import com.planetrealms.skyblock.world.WorldManagerConfig;
import com.planetrealms.toolkit.task.Tasks;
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

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                final Location loc = player.getLocation();
                if (!this.boundingBox.contains(loc.getX(), loc.getY(), loc.getZ())) continue;

                player.sendMessage(ColorUtils.color(PRMessages.TELEPORTED_NETHER_SPAWN_SAFETY.get()));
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

                        final PRPlayer prPlayer = INSTANCE.getPlayerManager().get(player);
                        final int amount = entry.getValue();

                        INSTANCE.getCustomActionManager().runActionAsync(
                                new PlayerActionContext(prPlayer),
                                MeteorConfig.REWARD_ACTIONS.get(),
                                Map.of(
                                        "<mined_blocks>", amount + ""
                                ),
                                true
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
            final int dx = x - centerX;
            final int dx2 = dx * dx;
            for (int y = lowY; y <= highY; y++) {
                final int dy = y - centerY;
                final int dy2 = dx2 + dy * dy;
                for (int z = lowZ; z <= highZ; z++) {
                    final int dz = z - centerZ;
                    final int distanceSquared = dy2 + dz * dz;
                    if (distanceSquared > squaredRadius) continue;

                    final Block block = world.getBlockAt(x, y, z);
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

    record MeteorBlockData(int x, int y, int z, @NotNull Material material) {
    }
}
