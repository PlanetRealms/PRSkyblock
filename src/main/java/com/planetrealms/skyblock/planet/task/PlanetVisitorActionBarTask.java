package com.planetrealms.skyblock.planet.task;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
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
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Reconciles visitor action bars with the currently loaded planets. Only one
 * ActionBar is registered per visitor; PRToolkit handles per-tick rendering,
 * prioritization, and dynamic PVP text.
 *
 * <p>Runs synchronously: Bukkit player/world access and action-bar registration
 * must not happen on an asynchronous task.</p>
 */
@NotNullByDefault
public final class PlanetVisitorActionBarTask extends AbstractTask {
    private final PlanetManager planetManager;
    private final PRPlayerManager playerManager;
    private final ActionBarManager actionBarManager;
    private final Map<UUID, ActiveBar> activeBars = new HashMap<>();

    private record ActiveBar(UUID planetId, Player player, ActionBar bar) {
    }

    public PlanetVisitorActionBarTask(PRSkyblock plugin) {
        super(plugin);
        this.planetManager = plugin.getPlanetManager();
        this.playerManager = plugin.getPlayerManager();
        this.actionBarManager = PRToolkit.INSTANCE.getActionBarManager();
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
    public void execute(TaskContext context) {
        final Set<UUID> visitors = new HashSet<>();

        for (PlanetInstance planet : planetManager.getValues()) {
            final PlanetData data = planet.getPlanetData();
            final World world = planet.getWorldInstance().getBukkitWorld();
            for (Player player : data.getVisitors()) {
                if (!player.isOnline() || !player.getWorld().equals(world))
                    continue;

                final UUID playerId = player.getUniqueId();
                visitors.add(playerId);

                final ActiveBar existing = activeBars.get(playerId);
                if (existing != null
                        && existing.planetId().equals(planet.getPlanetId())
                        && !existing.bar().isCancelled())
                    continue;

                if (existing != null)
                    remove(existing);

                final ActionBar bar = createBar(data, world);
                actionBarManager.addActionBar(player, bar);
                activeBars.put(playerId, new ActiveBar(planet.getPlanetId(), player, bar));
            }
        }

        final Iterator<Map.Entry<UUID, ActiveBar>> iterator = activeBars.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<UUID, ActiveBar> entry = iterator.next();
            if (visitors.contains(entry.getKey()))
                continue;

            remove(entry.getValue());
            iterator.remove();
        }
    }

    private ActionBar createBar(PlanetData data, World world) {
        final String ownerName = playerManager.getPlayerNameByIdSafe(data.getPlanetId());
        return ActionBar.builder()
                .condition(player -> player.getWorld().equals(world))
                .textProvider(_ -> {
                    final PlanetPVPMode mode = data.getSettings()
                            .<PlanetPVPMode>getSetting(PlanetSettingImpl.PVP)
                            .getValue();

                    final var owner = Placeholder.parsed("planet_owner", ownerName);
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

    private void remove(ActiveBar active) {
        actionBarManager.removeActionBar(active.player(), active.bar());
    }

    @Override
    public void onComplete(TaskContext context, Task.CompletionReason reason) {
        activeBars.values().forEach(this::remove);
        activeBars.clear();
    }
}
