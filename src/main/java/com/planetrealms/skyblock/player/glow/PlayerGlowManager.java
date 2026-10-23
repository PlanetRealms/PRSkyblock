package com.planetrealms.skyblock.player.glow;

import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.protocol.logging.DebugSourceImpl;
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

        // Keep the selected glow ID in PRPlayer even when its permission is revoked.
        // This way restoring permission makes the same selected glow active again.
        if (config == null)
            return;

        final AnimationState state = new AnimationState(glowId, config);
        activeGlows.put(playerId, state);
        if (state.color != null)
            this.setForViewers(player, state.color);
    }

    @Nullable AnimationState getActiveGlow(UUID playerId) {
        return activeGlows.get(playerId);
    }

    /**
     * The current animation color used by nametag/team plugins such as TAB.
     * Null means the glow is disabled (or currently at an off keyframe).
     */
    public @Nullable ChatColor getCurrentGlowColor(UUID playerId) {
        final AnimationState state = activeGlows.get(playerId);
        return state == null ? null : state.color;
    }

    void removeActiveGlow(Player player) {
        if (activeGlows.remove(player.getUniqueId()) != null)
            this.unsetForViewers(player);
    }

    void setForViewers(Player target, @Nullable ChatColor color) {
        for (Player viewer : Bukkit.getOnlinePlayers())
            this.setForViewer(target, viewer, color);
    }

    void setForViewer(Player target, Player viewer, @Nullable ChatColor color) {
        try {
            if (color == null)
                api.unsetGlowing(target, viewer);
            else if (Bukkit.getPluginManager().isPluginEnabled("TAB"))
                // TAB owns the player's scoreboard team. Only send the glowing
                // metadata flag; TAB applies the current color through %pr_glow_color%.
                api.setGlowing(target, viewer);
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
