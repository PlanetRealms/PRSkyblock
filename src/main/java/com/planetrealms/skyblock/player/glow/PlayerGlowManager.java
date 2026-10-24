package com.planetrealms.skyblock.player.glow;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.glow.config.GlowAnimationConfig;
import com.planetrealms.skyblock.player.glow.config.GlowAnimationConfigManager;
import com.planetrealms.skyblock.player.glow.config.GlowColorConfig;
import com.planetrealms.skyblock.player.glow.config.GlowColorConfigManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Applies a color sequence and a separate visibility animation to each player.
 * Minecraft synchronizes the native glow flag; the scoreboard team determines its color.
 * Active animation state is only accessed from the main thread.
 */
@NotNullByDefault
@RequiredArgsConstructor
public class PlayerGlowManager {
    private final GlowColorConfigManager colors;
    private final GlowAnimationConfigManager animations;

    @Getter(AccessLevel.PACKAGE)
    private final Map<UUID, AnimationState> activeGlows = new HashMap<>();

    // TAB/PlaceholderAPI can read asynchronously. Keep the current color in a thread-safe map,
    // including when the visibility animation is currently switched off.
    private final Map<UUID, ChatColor> teamColors = new ConcurrentHashMap<>();

    /**
     * Existing color permissions remain pr.glow.<color>.
     */
    public boolean ownsGlowColor(Player player, String colorId) {
        return colors.get(colorId) != null && player.hasPermission("pr.glow." + colorId);
    }

    /**
     * Visibility animations have independent permissions. No animation means steady and is free.
     */
    public boolean ownsGlowAnimation(Player player, String animationId) {
        return animations.get(animationId) != null && player.hasPermission("pr.glow.animation." + animationId);
    }

    @Unmodifiable
    public Set<String> getOwnedGlowColorIds(Player player) {
        return colors.getKeys().stream()
                .filter(id -> ownsGlowColor(player, id))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Unmodifiable
    public Set<String> getOwnedGlowAnimationIds(Player player) {
        return animations.getKeys().stream()
                .filter(id -> ownsGlowAnimation(player, id))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Selects only the color; the selected visibility animation is not changed.
     */
    public void setGlowColor(PRPlayer prPlayer, @Nullable String colorId) {
        final Player player = prPlayer.getOnlinePlayer();
        if (colorId != null) {
            if (colors.get(colorId) == null)
                throw new IllegalArgumentException("Unknown glow color: " + colorId);
            if (player == null || !this.ownsGlowColor(player, colorId))
                throw new IllegalArgumentException("Player does not own glow color: " + colorId);
        }

        prPlayer.setGlowId(colorId);
        if (player != null)
            this.refreshActiveGlow(player, prPlayer);
    }

    /**
     * Selects only the animation. Null means steady; the color is not changed.
     */
    public void setGlowAnimation(PRPlayer prPlayer, @Nullable String animationId) {
        final Player player = prPlayer.getOnlinePlayer();
        if (animationId != null) {
            if (animations.get(animationId) == null)
                throw new IllegalArgumentException("Unknown glow animation: " + animationId);
            if (player == null || !ownsGlowAnimation(player, animationId))
                throw new IllegalArgumentException("Player does not own glow animation: " + animationId);
        }

        prPlayer.setGlowAnimationId(animationId);
        if (player != null)
            this.refreshActiveGlow(player, prPlayer);
    }

    /**
     * Completely removes the glow selection and its visibility animation.
     */
    public void clearGlow(PRPlayer prPlayer) {
        prPlayer.setGlowId(null);
        prPlayer.setGlowAnimationId(null);
        final Player player = prPlayer.getOnlinePlayer();
        if (player != null)
            this.refreshActiveGlow(player, prPlayer);
    }

    /**
     * Refresh the runtime configuration and permissions without resetting an
     * unchanged color or animation timer. Revoked permissions do not erase selections.
     */
    void refreshActiveGlow(Player player, PRPlayer prPlayer) {
        final String selectedColorId = prPlayer.getGlowId();
        final GlowColorConfig colorConfig = selectedColorId != null && this.ownsGlowColor(player, selectedColorId)
                ? colors.get(selectedColorId)
                : null;

        final UUID playerId = player.getUniqueId();
        final @Nullable AnimationState current = activeGlows.get(playerId);

        if (colorConfig == null) {
            if (activeGlows.remove(playerId) != null)
                player.setGlowing(false);
            teamColors.remove(playerId);
            return;
        }

        final String selectedAnimationId = prPlayer.getGlowAnimationId();
        final GlowAnimationConfig animationConfig = selectedAnimationId != null && this.ownsGlowAnimation(player, selectedAnimationId)
                ? animations.get(selectedAnimationId)
                : null;

        boolean sameAnimation = current != null && Objects.equals(current.animationId, animationConfig == null ? null : selectedAnimationId);
        if (current != null && Objects.equals(current.colorId, selectedColorId) 
                && current.colorConfig == colorConfig 
                && current.animationConfig == animationConfig 
                && sameAnimation
        )
            return;

        final int colorTick = current != null && Objects.equals(current.colorId, selectedColorId) && current.colorConfig == colorConfig
                ? current.colorTick
                : 0;
        final int animationTick = current != null && current.animationConfig == animationConfig && sameAnimation
                ? current.animationTick 
                : 0;

        final AnimationState state = new AnimationState(
                selectedColorId,
                colorConfig,
                animationConfig == null ? null : selectedAnimationId,
                animationConfig,
                colorTick,
                animationTick
        );
        activeGlows.put(playerId, state);
        teamColors.put(playerId, state.color);
        player.setGlowing(state.visible);
    }

    /**
     * The current color remains available to TAB while the visibility animation is off.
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
     * Advance color and visibility on independent timelines.
     */
    void tickGlow(Player player, AnimationState state) {
        state.colorTick = (state.colorTick + 1) % state.colorConfig.durationTicks();
        final ChatColor nextColor = state.colorConfig.colorAt(state.colorTick);
        if (nextColor != state.color) {
            state.color = nextColor;
            teamColors.put(player.getUniqueId(), nextColor);
        }

        final boolean nextVisible;
        if (state.animationConfig == null) {
            nextVisible = true;
        } else {
            state.animationTick = (state.animationTick + 1) % state.animationConfig.durationTicks();
            nextVisible = state.animationConfig.visibleAt(state.animationTick);
        }

        if (nextVisible != state.visible) {
            state.visible = nextVisible;
            player.setGlowing(nextVisible);
        }
    }

    @NotNullByDefault
    static final class AnimationState {
        final String colorId;
        final GlowColorConfig colorConfig;
        final @Nullable String animationId;
        final @Nullable GlowAnimationConfig animationConfig;
        int colorTick;
        int animationTick;
        ChatColor color;
        boolean visible;

        private AnimationState(
                String colorId, 
                GlowColorConfig colorConfig,
                @Nullable String animationId,
                @Nullable GlowAnimationConfig animationConfig,
                int colorTick, 
                int animationTick
        ) {
            this.colorId = colorId;
            this.colorConfig = colorConfig;
            this.animationId = animationId;
            this.animationConfig = animationConfig;
            this.colorTick = colorTick;
            this.animationTick = animationTick;
            this.color = colorConfig.colorAt(colorTick);
            this.visible = animationConfig == null || animationConfig.visibleAt(animationTick);
        }
    }
}
