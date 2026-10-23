package com.planetrealms.skyblock.player.glow;

import com.planetrealms.glowingentities.GlowingEntities;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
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
@NotNullByDefault
@RequiredArgsConstructor
public class PlayerGlowManager {
    private final GlowConfigManager configs;
    private final GlowingEntities api;
    private final Map<UUID, AnimationState> activeGlows = new HashMap<>();
    private static final int PERMISSION_CHECK_INTERVAL_TICKS = 20;
    private int permissionCheckTicks;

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

    /**
     * Restore this player's selected glow and synchronize already-online glowing
     * players for the new receiver.
     */
    public void onJoin(PRPlayer data) {
        final Player viewer = data.getOnlinePlayer();
        if (viewer == null)
            return;

        this.synchronizeSelection(viewer, data.getGlowId());

        for (Player target : Bukkit.getOnlinePlayers()) {
            if (target.equals(viewer)) continue;

            final PRPlayer targetData = PRSkyblock.INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
            if (targetData != null)
                this.synchronizeSelection(target, targetData.getGlowId());

            final AnimationState state = activeGlows.get(target.getUniqueId());
            if (state != null && state.color != null)
                this.setForViewer(target, viewer, state.color);
        }
    }

    public void onQuit(Player player) {
        if (activeGlows.remove(player.getUniqueId()) != null)
            this.unsetForViewers(player);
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
                    this.synchronizeSelection(player, data.getGlowId());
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
            this.setForViewers(target, next);
        }
    }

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
