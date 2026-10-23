package com.planetrealms.skyblock.player.glow;

import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.glow.config.GlowConfig;
import com.planetrealms.skyblock.player.glow.config.GlowConfigManager;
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
            if (player == null || !ownsGlow(player, glowId))
                throw new IllegalArgumentException("Player does not own glow: " + glowId);
        }

        prPlayer.setGlowId(glowId);
        if (player != null)
            this.synchronizeSelection(player, glowId);
    }

    // FIXME rename since I don't understand what this is doing from the name
    private void synchronizeSelection(Player player, @Nullable String glowId) {
        final GlowConfig config = glowId != null && ownsGlow(player, glowId)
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

    private void setForViewers(Player target, @Nullable ChatColor color) {
        for (Player viewer : Bukkit.getOnlinePlayers())
            this.setForViewer(target, viewer, color);
    }

    private void setForViewer(Player target, Player viewer, @Nullable ChatColor color) {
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
    private static final class AnimationState {
        private final String id;
        private final GlowConfig config;
        private int tick;
        private @Nullable ChatColor color;

        private AnimationState(String id, GlowConfig config) {
            this.id = id;
            this.config = config;
            this.color = config.colorAt(0);
        }
    }
}
