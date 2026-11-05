package com.planetrealms.skyblock.planet.task;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.PRToolkit;
import com.planetrealms.toolkit.actionbar.ActionBar;
import com.planetrealms.toolkit.actionbar.ActionBarManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.Task;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Maintains a view of visitors to loaded planets for one shared action bar.
 * PRToolkit renders the bar every tick and handles action bar priorities.
 *
 * <p>This task runs on the main thread because inspecting Bukkit players
 * and their worlds is not safe asynchronously.</p>
 */
@NotNullByDefault
public final class PlanetVisitorActionBarTask extends AbstractTask {
    private final PlanetManager planetManager;
    private final PRPlayerManager playerManager;
    private final ActionBarManager actionBarManager;
    private final Map<UUID, PlanetInstance> visitors = new HashMap<>();
    private final ActionBar actionBar;

    public PlanetVisitorActionBarTask(PRSkyblock plugin) {
        super(plugin);
        this.planetManager = plugin.getPlanetManager();
        this.playerManager = plugin.getPlayerManager();
        this.actionBarManager = PRToolkit.INSTANCE.getActionBarManager();
        this.actionBar = ActionBar.builder()
                .condition(player -> {
                    final PlanetInstance planet = visitors.get(player.getUniqueId());
                    return planet != null
                            && player.getWorld().equals(planet.getWorldInstance().getBukkitWorld());
                })
                .textProvider(player -> {
                    final PlanetInstance planet = visitors.get(player.getUniqueId());
                    final PlanetPVPMode mode = planet.getPlanetData().getSettings()
                            .<PlanetPVPMode>getSetting(PlanetSettingImpl.PVP)
                            .getValue();
                    final var owner = Placeholder.parsed(
                            "planet_owner",
                            playerManager.getPlayerNameByIdSafe(planet.getPlanetId())
                    );
                    return switch (mode) {
                        case DISABLED -> ColorUtils.color(
                                PRMessages.PLANET_PVP_MODE_DISABLED_ACTIONBAR.get(),
                                owner
                        );
                        case MEMBERS_ONLY -> ColorUtils.color(
                                PRMessages.PLANET_PVP_MODE_MEMBERS_ONLY_ACTIONBAR.get(),
                                owner
                        );
                        case EVERYONE -> ColorUtils.color(
                                PRMessages.PLANET_PVP_MODE_EVERYONE_ACTIONBAR.get(),
                                owner
                        );
                    };
                })
                .build();
    }

    @Override
    protected TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(10L)
                .timeUnit(CustomTimeUnit.TICKS)
                .async(false)
                .build();
    }

    @Override
    public void onStart(TaskContext context) {
        actionBarManager.addGlobalActionBar(actionBar);
    }

    @Override
    public void execute(TaskContext context) {
        visitors.clear();
        for (PlanetInstance planet : planetManager.getValues()) {
            final var world = planet.getWorldInstance().getBukkitWorld();
            for (Player player : planet.getPlanetData().getVisitors()) {
                if (player.isOnline() && player.getWorld().equals(world))
                    visitors.put(player.getUniqueId(), planet);
            }
        }
    }

    @Override
    public void onComplete(TaskContext context, Task.CompletionReason reason) {
        actionBarManager.removeGlobalActionBar(actionBar);
        visitors.clear();
    }
}
