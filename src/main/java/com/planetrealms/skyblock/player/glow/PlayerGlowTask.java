package com.planetrealms.skyblock.player.glow;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@NotNullByDefault
public class PlayerGlowTask extends AbstractTask {
    private final PlayerGlowManager manager;
    private static final int PERMISSION_CHECK_INTERVAL_TICKS = 20;
    private int permissionCheckTicks;

    public PlayerGlowTask(PRSkyblock plugin) {
        super(plugin);
        this.manager = plugin.getPlayerGlowManager();
    }

    @Override
    protected TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(TaskContext taskContext) {
        // Permissions can change while the player remains online. Recheck occasionally,
        // including players whose saved glow is currently locked, so granting it reactivates it.
        if (++permissionCheckTicks >= PERMISSION_CHECK_INTERVAL_TICKS) {
            permissionCheckTicks = 0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                final PRPlayer prPlayer = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
                if (prPlayer != null)
                    manager.refreshActiveGlow(player, prPlayer.getGlowId());
            }
        }

        final Iterator<Map.Entry<UUID, PlayerGlowManager.AnimationState>> iterator = manager.getActiveGlows().entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<UUID, PlayerGlowManager.AnimationState> entry = iterator.next();
            final Player target = Bukkit.getPlayer(entry.getKey());
            if (target == null) {
                iterator.remove();
                continue;
            }

            final PlayerGlowManager.AnimationState state = entry.getValue();
            state.tick = (state.tick + 1) % state.config.durationTicks();
            final @Nullable ChatColor next = state.config.colorAt(state.tick);
            if (next == state.color)
                continue;

            state.color = next;
            manager.applyAnimationColor(target, state, next);
        }
    }
}
