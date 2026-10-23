package com.planetrealms.skyblock.player.glow;

import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.glow.config.GlowConfig;
import com.planetrealms.skyblock.player.glow.config.GlowConfigManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Applies saved player glow selections with GlowingEntities, which operates per viewer.
 * All methods are called on the server thread.
 */
@NotNullByDefault
@RequiredArgsConstructor
public class PlayerGlowManager {
    private final GlowConfigManager configs;
    private final GlowingEntities api;
    @Getter(AccessLevel.PACKAGE)
    private final Map<UUID, AnimationState> activeGlows = new HashMap<>();
    // TAB requests placeholders asynchronously; do not expose the mutable animation map to it.
    // Keep the last non-null color during off frames, so the next blink does not flash white.
    private final Map<UUID, ChatColor> teamColors = new ConcurrentHashMap<>();
    private static final long TAB_TEAM_COLOR_DELAY_TICKS = 3L;

    /**
     * Owning a glow is determined by a permission, not by any saved collection.
     * e.g. rainbow.json is unlocked through pr.glow.rainbow.
     */
    public boolean ownsGlow(Player player, String glowId) {
        return configs.get(glowId) != null && player.hasPermission("pr.glow." + glowId);
    }

    public Set<String> getOwnedGlowIds(Player player) {
        return Set.copyOf(configs.getKeys().stream()
                .filter(id -> this.ownsGlow(player, id))
                .toList());
    }

    /**
     * Select one of the player's unlocked glows. Only the selection is persisted.
     */
    public void setGlow(PRPlayer prPlayer, @Nullable String glowId) {
        final Player player = prPlayer.getOnlinePlayer();
        if (glowId != null) {
            if (configs.get(glowId) == null)
                throw new IllegalArgumentException("Unknown glow ID: " + glowId);
        }

        prPlayer.setGlowId(glowId);
        if (player != null)
            this.refreshActiveGlow(player, glowId);
    }

    /**
     * Refreshes the player's active glow to match their saved selection, permissions,
     * and current configuration. An unchanged animation is left running.
     */
    void refreshActiveGlow(Player player, @Nullable String glowId) {
        final GlowConfig config = glowId != null && this.ownsGlow(player, glowId)
                ? configs.get(glowId)
                : null;

        final UUID playerId = player.getUniqueId();
        final AnimationState current = activeGlows.get(playerId);
        if (current != null && Objects.equals(current.id, glowId) && current.config == config)
            return;

        if (activeGlows.remove(playerId) != null)
            this.unsetForViewers(player);

        // Keep the saved selection even when its permission is revoked.
        if (config == null) {
            teamColors.remove(playerId);
            return;
        }

        final AnimationState state = new AnimationState(glowId, config);
        activeGlows.put(playerId, state);
        if (state.color != null) {
            teamColors.put(playerId, state.color);
            this.showWhenTeamColorIsReady(player, state);
        } else {
            teamColors.remove(playerId);
        }
    }

    @Nullable AnimationState getActiveGlow(UUID playerId) {
        return activeGlows.get(playerId);
    }

    /**
     * The color of the player's scoreboard team, also while the glow is temporarily off.
     * Read by TAB's asynchronous PlaceholderAPI refresh thread.
     */
    public @Nullable ChatColor getCurrentGlowColor(UUID playerId) {
        return teamColors.get(playerId);
    }

    void removeActiveGlow(Player player) {
        teamColors.remove(player.getUniqueId());
        if (activeGlows.remove(player.getUniqueId()) != null)
            this.unsetForViewers(player);
    }

    /**
     * Update the color exposed to TAB before making the animation change visible.
     */
    void applyAnimationColor(Player target, AnimationState state, @Nullable ChatColor next) {
        if (next == null) {
            this.setForViewers(target, null);
            return; // Keep the previous team color for the next on frame.
        }

        final boolean needsInitialTeamColor = teamColors.put(target.getUniqueId(), next) == null;
        if (needsInitialTeamColor)
            this.showWhenTeamColorIsReady(target, state);
        else
            this.setForViewers(target, next);
    }

    /**
     * TAB refreshes %pr_glow_color% separately from the glow metadata. Never
     * enable the native glowing flag before TAB can send the colored team.
     */
    private void showWhenTeamColorIsReady(Player target, AnimationState state) {
        if (!isTabEnabled()) {
            this.setForViewers(target, state.color);
            return;
        }

        Bukkit.getScheduler().runTaskLater(PRSkyblock.INSTANCE, () -> {
            if (!target.isOnline() || activeGlows.get(target.getUniqueId()) != state || state.color == null)
                return;
            this.setForViewers(target, state.color);
        }, TAB_TEAM_COLOR_DELAY_TICKS);
    }

    /**
     * For TAB, the server's normal entity metadata already keeps newly tracking
     * viewers in sync. Only the per-viewer GlowingEntities fallback needs a
     * resync after its entity starts being tracked.
     */
    void showToTrackingViewer(Player target, Player viewer) {
        if (isTabEnabled())
            return;

        final long delay = 1L;
        Bukkit.getScheduler().runTaskLater(PRSkyblock.INSTANCE, () -> {
            if (!target.isOnline() || !viewer.isOnline() || !target.isTrackedBy(viewer))
                return;

            // Clear the previous packet state even if this animation is currently off.
            // This also prevents a stale effect when the viewer tracks the player again.
            try {
                api.unsetGlowing(target, viewer);
            } catch (ReflectiveOperationException exception) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_DATA,
                        "Failed to reset glow for " + target.getName() + " to " + viewer.getName(), exception
                );
                return;
            }

            final AnimationState state = activeGlows.get(target.getUniqueId());
            if (state != null && state.color != null)
                this.setForViewer(target, viewer, state.color);
        }, delay);
    }

    private boolean isTabEnabled() {
        return Bukkit.getPluginManager().isPluginEnabled("TAB");
    }

    void setForViewers(Player target, @Nullable ChatColor color) {
        if (isTabEnabled()) {
            // Everyone sees the same glow. Let Minecraft synchronize the
            // entity flag to trackers and the player themself; TAB owns its color.
            // Per-viewer metadata packets can become stale on the local player.
            target.setGlowing(color != null);
            return;
        }

        // Without TAB the GlowingEntities API provides the colored team.
        // Avoid initializing packet glow for players not yet tracking the target.
        for (Player viewer : target.getTrackedBy())
            this.setForViewer(target, viewer, color);
        this.setForViewer(target, target, color);
    }

    void setForViewer(Player target, Player viewer, @Nullable ChatColor color) {
        try {
            if (color == null)
                api.unsetGlowing(target, viewer);
            else
                api.setGlowing(target, viewer, color);
        } catch (ReflectiveOperationException exception) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    "Failed to apply glow for " + target.getName() + " to " + viewer.getName(), exception
            );
        }
    }

    private void unsetForViewers(Player target) {
        if (isTabEnabled()) {
            target.setGlowing(false);
            return;
        }

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            try {
                api.unsetGlowing(target, viewer);
            } catch (ReflectiveOperationException exception) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_DATA,
                        "Failed to remove glow for " + target.getName() + " from " + viewer.getName(), exception
                );
            }
        }
    }

    @NotNullByDefault
    static final class AnimationState {
        final String id;
        final GlowConfig config;
        int tick;
        @Nullable ChatColor color;

        private AnimationState(String id, GlowConfig config) {
            this.id = id;
            this.config = config;
            this.color = config.colorAt(0);
        }
    }
}
