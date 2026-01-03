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
import org.bukkit.World;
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

    // FIXME we need the portal enter to be instant like in creative mode
    //      use EntityPortalEnterEvent?
    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        System.out.println("PORTAL ENTER EVENT");
        final Player player = event.getPlayer();
        final World world = player.getWorld();

        if (WorldManagerConfig.SPAWN_LOCATION.get().getWorld().equals(world)) {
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

                                player.setVelocity(player.getLocation().getDirection().multiply(-1.25));
                                // can't immediately open a menu cuz of the portal
                                this.taskScheduler.schedule(Tasks.later(INSTANCE, 10L, ctx2 -> new MenuGUI(mlpPlayer, menuConfig).show(player)));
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
