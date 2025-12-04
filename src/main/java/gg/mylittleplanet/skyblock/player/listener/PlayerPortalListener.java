package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPortalListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        final Player player = event.getPlayer();
        final String worldName = player.getWorld().getName();

        if (WorldManagerConfig.SPAWN_WORLD_NAME.get().equals(worldName)) {
            event.setCancelled(true);

            final UUID playerId = player.getUniqueId();
            final UUID playerPlanetId = this.playerManager.getPlanetIdForPlayer(playerId);

            taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                    planetManager.runActionLocalOrRemoteSync(
                            "spawn_portal",
                            player,
                            playerPlanetId,
                            planetInstance -> this.executePlanetGo(player),
                            (server, remotePlanetData) -> this.executePlanetGo(player),
                            () -> {
                                // No planet found, we can execute /planet create.
                                final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().getOrThrow(PlanetGlobalConfig.PLANET_CREATION_MENU.get());
                                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

                                player.teleportAsync(WorldManagerConfig.SPAWN_LOCATION.get());
                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> new MenuGUI(mlpPlayer, menuConfig).show(player)));
                            }
                    )));
            return;
        }

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(player.getWorld().getName());
        if (planet != null) {
            player.performCommand("nether");
            event.setCancelled(true);
        }
    }

    private void executePlanetGo(@NotNull Player player) {
        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.performCommand("planet go")));
    }
}
