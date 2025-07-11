package gg.mylittleplanet.skyblock.world;

import com.infernalsuite.aswm.api.AdvancedSlimePaperAPI;
import com.infernalsuite.aswm.api.exceptions.CorruptedWorldException;
import com.infernalsuite.aswm.api.exceptions.NewerFormatException;
import com.infernalsuite.aswm.api.exceptions.UnknownWorldException;
import com.infernalsuite.aswm.api.exceptions.WorldAlreadyExistsException;
import com.infernalsuite.aswm.api.world.SlimeWorld;
import com.infernalsuite.aswm.api.world.properties.SlimePropertyMap;
import com.infernalsuite.aswm.loaders.mongo.MongoLoader;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PlanetWorldManager {
    private final @NotNull MLPSkyblock plugin;
    private final @NotNull Logger logger;
    private final @NotNull TaskScheduler scheduler;
    private final @NotNull MongoLoader slimeLoader;
    private final @NotNull AdvancedSlimePaperAPI slimePaperAPI;
    private SlimeWorld startWorld;
    private final CountDownLatch startWorldLoadLatch = new CountDownLatch(1);
    private volatile boolean startWorldLoaded = false;

    public PlanetWorldManager(@NotNull MLPSkyblock plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.slimeLoader = plugin.getSlimeLoader();
        this.slimePaperAPI = plugin.getSlimePaperAPI();
    }

    public void loadStartWorldAsync() {
        scheduler.schedule(Tasks.async(plugin, ctx -> {
            final String worldName = WorldManagerConfig.START_WORLD_NAME.getValue();
            try {
                this.startWorld = slimePaperAPI.readWorld(slimeLoader, worldName, false, new SlimePropertyMap());
                logger.info("Successfully loaded start world: " + worldName);
                startWorldLoaded = true;
            } catch (IOException | CorruptedWorldException | NewerFormatException | UnknownWorldException e) {
                logger.log(Level.SEVERE, "Failed to load start world: " + e.getMessage());
                Bukkit.getPluginManager().disablePlugin(plugin);
            } finally {
                startWorldLoadLatch.countDown();
            }
        }));
    }

    public @NotNull CompletableFuture<@Nullable World> getPlayerPlanetWorld(@NotNull UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Wait until start world is loaded
                startWorldLoadLatch.await();

                if (!startWorldLoaded) {
                    logger.warning("Start world failed to load, cannot load player planet: " + uuid);
                    return null;
                }

                System.out.println("PROPERTY MAP: " + new SlimePropertyMap().toCompound());
                try {
                    final SlimeWorld world = slimePaperAPI.readWorld(slimeLoader, uuid.toString(), false, new SlimePropertyMap());
                    // Convert SlimeWorld to Bukkit World and return it
                    scheduler.schedule(Tasks.sync(plugin, ctx -> {
                        final SlimeWorld loadedWorld = slimePaperAPI.loadWorld(world, true);
                        return Bukkit.getWorld(loadedWorld.getName());
                    }));
                } catch (UnknownWorldException e) {
                    // FIXME create a new world
                    logger.info("Player planet not found, creating new planet for player: " + uuid);
                    final World newWorld = this.createStartWorldForPlayer(uuid);
                    if (newWorld != null) {
                        return newWorld;
                    } else {
                        logger.warning("Failed to create new planet for player: " + uuid);
                        return null;
                    }
                } catch (NewerFormatException | CorruptedWorldException | IOException e) {
                    logger.log(Level.WARNING, "Failed to load player planet: " + e.getMessage(), e);
                    return null;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.log(Level.WARNING, "Thread interrupted while waiting for start world", e);
                return null;
            }
        });
    }

    private @NotNull CompletableFuture<@Nullable World> createStartWorldForPlayer(@NotNull UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!startWorldLoaded) {
                    logger.warning("Start world is not loaded, cannot create player planet: " + uuid);
                    return null;
                }

                // Create a new world for the player based on the start world
                final SlimeWorld newWorld = startWorld.clone(uuid.toString(), slimeLoader);
                scheduler.schedule(Tasks.sync(plugin, ctx -> {
                    final SlimeWorld loadedWorld = slimePaperAPI.loadWorld(newWorld, true);

                    logger.info("Created new planet for player: " + uuid);
                    return Bukkit.getWorld(loadedWorld.getName());
                });
            } catch (IOException | WorldAlreadyExistsException e) {
                logger.log(Level.SEVERE, "Failed to create planet for player: " + uuid, e);
                return null;
            }
        });
    }
}