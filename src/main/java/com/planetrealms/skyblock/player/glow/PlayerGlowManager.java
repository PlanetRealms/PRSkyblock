package com.planetrealms.skyblock.player.glow;

import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.glow.config.GlowConfig;
import com.planetrealms.skyblock.player.glow.config.GlowConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Applies saved player glow selections with GlowingEntities, which operates per viewer.
 * All methods are called on the server thread.
 */
public class PlayerGlowManager {
    private final GlowConfigManager configs;
    private final GlowingEntities api;
    private final Map<UUID, AnimationState> activeGlows = new HashMap<>();
    private static final int PERMISSION_CHECK_INTERVAL_TICKS = 20;
    private int permissionCheckTicks;

    public PlayerGlowManager(@NotNull PRSkyblock plugin) {
        this.configs = plugin.getGlowConfigManager();
        this.api = plugin.getGlowingEntities();
    }

    /**
     * Owning a glow is determined by a permission, not by any saved collection.
     * e.g. rainbow.json is unlocked through pr.glow.rainbow.
     */
    public boolean ownsGlow(@NotNull Player player, @NotNull String glowId) {
        return configs.get(glowId) != null && player.hasPermission("pr.glow." + glowId);
    }

    public @NotNull Set<String> getOwnedGlowIds(@NotNull Player player) {
        return Set.copyOf(configs.getKeys().stream()
                .filter(id -> ownsGlow(player, id))
                .toList());
    }

    /**
     * Select one of the player's unlocked glows. Only the selection is persisted.
     */
    public void setGlow(@NotNull PRPlayer data, @Nullable String glowId) {
        final Player player = data.getOnlinePlayer();
        if (glowId != null) {
            if (configs.get(glowId) == null)
                throw new IllegalArgumentException("Unknown glow ID: " + glowId);
            if (player == null || !ownsGlow(player, glowId))
                throw new IllegalArgumentException("Player does not own glow: " + glowId);
        }

        data.setGlowId(glowId);
        if (player != null)
            synchronizeSelection(player, glowId);
    }

    /**
     * Restore this player's selected glow and synchronize already-online glowing
     * players for the new receiver.
     */
    public void onJoin(@NotNull PRPlayer data) {
        final Player viewer = data.getOnlinePlayer();
        if (viewer == null)
            return;

        synchronizeSelection(viewer, data.getGlowId());

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(viewer))
                continue;

            final PRPlayer targetData = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
            if (targetData != null)
                synchronizeSelection(target, targetData.getGlowId());

            final AnimationState state = activeGlows.get(target.getUniqueId());
            if (state != null && state.color != null)
                setForViewer(target, viewer, state.color);
        }
    }

    public void onQuit(@NotNull Player player) {
        if (activeGlows.remove(player.getUniqueId()) != null)
            unsetForViewers(player);
    }

    /**
     * Advance all active animations by one server tick. Send changes only when
     * crossing a keyframe that actually changes the color.
     */
    public void tick() {
        // Permissions can change while the player remains online. Recheck occasionally,
        // including players whose saved glow is currently locked, so granting it reactivates it.
        if (++permissionCheckTicks >= PERMISSION_CHECK_INTERVAL_TICKS) {
            permissionCheckTicks = 0;
            for (Player player : Bukkit.getOnlinePlayers()) {
                final PRPlayer data = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
                if (data != null)
                    synchronizeSelection(player, data.getGlowId());
            }
        }

        final Iterator<Map.Entry<UUID, AnimationState>> iterator = activeGlows.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<UUID, AnimationState> entry = iterator.next();
            final Player target = Bukkit.getPlayer(entry.getKey());
            if (target == null) {
                iterator.remove();
                continue;
            }

            final AnimationState state = entry.getValue();
            state.tick = (state.tick + 1) % state.config.durationTicks();
            final ChatColor next = state.config.colorAt(state.tick);
            if (next == state.color)
                continue;

            state.color = next;
            setForViewers(target, next);
        }
    }

    /**
     * Remove packet-based effects without changing the saved glow selections.
     */
    public void shutdown() {
        for (UUID playerId : activeGlows.keySet()) {
            final Player player = Bukkit.getPlayer(playerId);
            if (player != null)
                unsetForViewers(player);
        }
        activeGlows.clear();
    }

    private void synchronizeSelection(@NotNull Player player, @Nullable String glowId) {
        final GlowConfig config = glowId != null && ownsGlow(player, glowId)
                ? configs.get(glowId)
                : null;

        final UUID playerId = player.getUniqueId();
        final AnimationState current = activeGlows.get(playerId);
        if (current != null && Objects.equals(current.id, glowId) && current.config == config)
            return;

        if (activeGlows.remove(playerId) != null)
            unsetForViewers(player);

        // Keep the selected glow ID in PRPlayer even when its permission is revoked.
        // This way restoring permission makes the same selected glow active again.
        if (config == null)
            return;

        final AnimationState state = new AnimationState(glowId, config);
        activeGlows.put(playerId, state);
        if (state.color != null)
            setForViewers(player, state.color);
    }

    private void setForViewers(@NotNull Player target, @Nullable ChatColor color) {
        for (Player viewer : Bukkit.getOnlinePlayers())
            setForViewer(target, viewer, color);
    }

    private void setForViewer(@NotNull Player target, @NotNull Player viewer, @Nullable ChatColor color) {
        try {
            if (color == null)
                api.unsetGlowing(target, viewer);
            else
                api.setGlowing(target, viewer, color);
        } catch (ReflectiveOperationException exception) {
            DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_DATA,
                    "Failed to apply glow for " + target.getName() + " to " + viewer.getName(), exception);
        }
    }

    private void unsetForViewers(@NotNull Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            try {
                api.unsetGlowing(target, viewer);
            } catch (ReflectiveOperationException exception) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_DATA,
                        "Failed to remove glow for " + target.getName() + " from " + viewer.getName(), exception);
            }
        }
    }

    private static final class AnimationState {
        private final String id;
        private final GlowConfig config;
        private int tick;
        private @Nullable ChatColor color;

        private AnimationState(@NotNull String id, @NotNull GlowConfig config) {
            this.id = id;
            this.config = Objects.requireNonNull(config);
            this.color = config.colorAt(0);
        }
    }
}
