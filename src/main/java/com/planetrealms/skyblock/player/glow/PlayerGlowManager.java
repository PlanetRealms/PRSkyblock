package com.planetrealms.skyblock.player.glow;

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

/**
 * Manages player glows with Minecraft's native entity flag.
 * The team color is exposed through a placeholder for the scoreboard plugin.
 */
@NotNullByDefault
@RequiredArgsConstructor
public class PlayerGlowManager {
    private final GlowConfigManager configs;
    @Getter(AccessLevel.PACKAGE)
    private final Map<UUID, AnimationState> activeGlows = new HashMap<>();
    // Placeholder evaluation may happen asynchronously. Retain the last color
    // during off frames to prevent the next blink from appearing white.
    private final Map<UUID, ChatColor> teamColors = new ConcurrentHashMap<>();
    private static final long INITIAL_GLOW_DELAY_TICKS = 3L;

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
            player.setGlowing(false);

        // Keep the saved selection even when its permission is revoked.
        if (config == null) {
            teamColors.remove(playerId);
            return;
        }

        final AnimationState state = new AnimationState(glowId, config);
        activeGlows.put(playerId, state);
        if (state.color != null) {
            teamColors.put(playerId, state.color);
            this.showAfterColorRefresh(player, state);
        } else {
            teamColors.remove(playerId);
        }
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
            player.setGlowing(false);
    }

    /**
     * Update the color exposed to TAB before making the animation change visible.
     */
    void applyAnimationColor(Player target, AnimationState state, @Nullable ChatColor next) {
        if (next == null) {
            target.setGlowing(false);
            return; // Retain the previous team color for the next on frame.
        }

        final boolean needsInitialTeamColor = teamColors.put(target.getUniqueId(), next) == null;
        if (needsInitialTeamColor)
            this.showAfterColorRefresh(target, state);
        else
            target.setGlowing(true);
    }

    /**
     * Allow the team color placeholder to refresh before enabling the glow,
     * avoiding a brief white outline on first activation.
     */
    private void showAfterColorRefresh(Player target, AnimationState state) {
        Bukkit.getScheduler().runTaskLater(PRSkyblock.INSTANCE, () -> {
            if (!target.isOnline() || activeGlows.get(target.getUniqueId()) != state || state.color == null)
                return;
            target.setGlowing(true);
        }, INITIAL_GLOW_DELAY_TICKS);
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
