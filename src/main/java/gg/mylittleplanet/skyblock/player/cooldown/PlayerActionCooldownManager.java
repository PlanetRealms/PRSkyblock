package gg.mylittleplanet.skyblock.player.cooldown;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Manages cooldowns for player actions.
 * This class allows you to add cooldowns for specific actions and checks if a player is still on cooldown.
 * If a player tries to perform an action while on cooldown, it sends a message and plays a sound.
 */
public class PlayerActionCooldownManager {
    private final @NotNull Map<UUID, @NotNull Map<@NotNull String, @NotNull Long>> playerActionTimestamps = new ConcurrentHashMap<>();

    public PlayerActionCooldownManager() {
        this.runExpiryTask();
    }

    private void runExpiryTask() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            long currentTime = System.currentTimeMillis();
            playerActionTimestamps.forEach((playerId, actions) ->
                actions.entrySet().removeIf(entry -> entry.getValue() <= currentTime)
            );
        }));
    }

    /**
     * Adds an action cooldown for the player.
     * This method will always add the cooldown, regardless of whether the player is already on cooldown.
     *
     * @param player The player to add the cooldown for.
     * @param action The action to add the cooldown for.
     * @param cooldownMillis The duration of the cooldown in milliseconds.
     */
    public void addActionCooldown(@NotNull Player player, @NotNull String action, long cooldownMillis) {
        final UUID playerId = player.getUniqueId();
        this.playerActionTimestamps
            .computeIfAbsent(playerId, k -> new HashMap<>())
            .put(action, System.currentTimeMillis() + cooldownMillis);
    }

    /**
     * Adds an action cooldown for the player.
     * If the player is already on cooldown for the action, it will not add a new cooldown.
     * If the player is not on cooldown, it will add the cooldown and return true.
     *
     * @param player The player to add the cooldown for.
     * @param action The action to add the cooldown for.
     * @param cooldownMillis The duration of the cooldown in milliseconds.
     * @return true if the cooldown was added, false if the player is still on cooldown for that action.
     */
    public boolean addAndHandleActionCooldown(@NotNull Player player, @NotNull String action, long cooldownMillis) {
        final UUID playerId = player.getUniqueId();

        if (this.handleActionCooldown(player, action))
            return false; // Action is still on cooldown

        this.playerActionTimestamps
            .computeIfAbsent(playerId, k -> new HashMap<>())
            .put(action, System.currentTimeMillis() + cooldownMillis);

        return true;
    }

    /**
     * Checks if the player is on cooldown for the specified action.
     * If they are, it sends a message and plays a sound.
     *
     * @param player The player to check.
     * @param action The action to check cooldown for.
     * @return true if the player is on cooldown, false otherwise.
     */
    public boolean handleActionCooldown(@NotNull Player player, @NotNull String action) {
        final Map<String, Long> actions = this.playerActionTimestamps.get(player.getUniqueId());
        if (actions == null) return false;

        final Long cooldownEnd = actions.get(action);
        if (cooldownEnd == null) return false;

        if (System.currentTimeMillis() < cooldownEnd) {
            player.sendMessage(ColorUtils.color(MLPMessages.ACTION_RATE_LIMIT.getValue()));
            INSTANCE.getSounds().get("action-rate-limit").play(player.getLocation());
            return true;
        }

        return false;
    }
}
