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

    public PlayerGlowManager(@NotNull PRSkyblock plugin) {
        this.configs = plugin.getGlowConfigManager();
        this.api = plugin.getGlowingEntities();
    }

    /**
     * Change a player's persistent selection and immediately update all current viewers.
     * The caller must supply a configured glow ID, or null to disable the effect.
     */
    public void setGlow(@NotNull PRPlayer data, @Nullable String glowId) {
        if (glowId != null && configs.get(glowId) == null)
            throw new IllegalArgumentException("Unknown glow ID: " + glowId);

        data.setGlowId(glowId);
        final Player player = data.getOnlinePlayer();
        if (player != null)
            refresh(player, glowId);
    }

    /**
     * Restore this player's selected glow and synchronize already-online glowing
     * players for the new receiver.
     */
    public void onJoin(@NotNull PRPlayer data) {
        final Player viewer = data.getOnlinePlayer();
        if (viewer == null)
            return;

        refresh(viewer, data.getGlowId());

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(viewer))
                continue;

            AnimationState state = activeGlows.get(target.getUniqueId());
            if (state == null) {
                final PRPlayer targetData = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
                if (targetData == null)
                    continue;
                state = start(target, targetData.getGlowId());
            }
            if (state != null)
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

    private void refresh(@NotNull Player player, @Nullable String glowId) {
        if (activeGlows.remove(player.getUniqueId()) != null)
            unsetForViewers(player);

        final AnimationState state = start(player, glowId);
        if (state != null)
            setForViewers(player, state.color);
    }

    private @Nullable AnimationState start(@NotNull Player player, @Nullable String glowId) {
        if (glowId == null)
            return null;

        final GlowConfig config = configs.get(glowId);
        if (config == null)
            return null; // Retain the saved ID in case the missing config is restored later.

        final AnimationState state = new AnimationState(config);
        activeGlows.put(player.getUniqueId(), state);
        return state;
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
        private final GlowConfig config;
        private int tick;
        private @Nullable ChatColor color;

        private AnimationState(@NotNull GlowConfig config) {
            this.config = Objects.requireNonNull(config);
            this.color = config.colorAt(0);
        }
    }
}
