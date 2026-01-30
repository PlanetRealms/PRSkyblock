package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

@Getter
public class FishingReelMinigameTask extends AbstractTask {

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;
    private final @NotNull FishingBiteRushTask rushTask;

    // Slider configuration
    private static final int SLIDER_WIDTH = 32;
    private static final int TARGET_ZONE_SIZE = 5;
    private static final String SLIDER_CHAR = "|";
    private static final String CURSOR_CHAR = "⬤";

    // Timing
    private static final double BASE_CURSOR_SPEED = 0.08;
    private static final double SPEED_VARIANCE = 0.03;

    // Rewards/penalties
    private static final double PULL_AMOUNT_ON_SUCCESS = 0.8;
    private static final long EXTEND_TICKS_ON_SUCCESS = 40L;
    private static final double CATCH_DISTANCE = 2.5;

    // State
    private double cursorPosition = 0;
    private double cursorSpeed = BASE_CURSOR_SPEED;
    private int cursorDirection = 1;
    private double targetZoneStart = 0;
    @Setter
    private boolean reelAttempted = false;

    // Difficulty scaling
    private int successCount = 0;
    private int failCount = 0;

    public FishingReelMinigameTask(@NotNull JavaPlugin plugin,
                                   @NotNull FishingFloatHookTask floatHookTask,
                                   @NotNull FishingBiteRushTask rushTask) {
        super(plugin);
        this.plugin = plugin;
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();
        this.rushTask = rushTask;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(() -> fishHookInstance.isValid() && rushTask.isRunning())
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        cursorPosition = 0;
        cursorDirection = 1;
        cursorSpeed = BASE_CURSOR_SPEED;
        successCount = 0;
        failCount = 0;
        reelAttempted = false;
        randomizeTargetZone();
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        final MLPPlayer mlpPlayer = fishHookInstance.getOwner();
        final Player player = mlpPlayer.getOnlinePlayer();

        if (player == null) {
            context.cancel();
            return;
        }

        // === Move cursor ===
        cursorPosition += cursorSpeed * cursorDirection;

        // Bounce off edges
        if (cursorPosition >= 1.0) {
            cursorPosition = 1.0;
            cursorDirection = -1;
            randomizeCursorSpeed();
        } else if (cursorPosition <= 0.0) {
            cursorPosition = 0.0;
            cursorDirection = 1;
            randomizeCursorSpeed();
        }

        // === Check for reel attempt ===
        if (reelAttempted) {
            reelAttempted = false;
            handleReelAttempt(player, context);
        }

        // === Check win condition ===
        double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            context.cancel();
            onFishCaught(player);
            return;
        }

        // === Render action bar ===
        player.sendActionBar(buildSliderComponent(player));
    }

    private void handleReelAttempt(@NotNull Player player, @NotNull TaskContext context) {
        boolean inTargetZone = isInTargetZone();

        if (inTargetZone) {
            onSuccess(player, context);
        } else {
            onFailure(player);
        }
    }

    private void onSuccess(@NotNull Player player, @NotNull TaskContext context) {
        System.out.println("Reel SUCCESS");
        successCount++;

        // Pull fish closer
        rushTask.pullCloser(player, PULL_AMOUNT_ON_SUCCESS);

        // Extend rush duration so player has more time
        rushTask.extendDuration(EXTEND_TICKS_ON_SUCCESS);

        // Move target zone and increase difficulty slightly
        randomizeTargetZone();
        cursorSpeed = Math.min(BASE_CURSOR_SPEED + (successCount * 0.01), 0.18);

        // Check if caught after pulling
        double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            context.cancel();
            onFishCaught(player);
            return;
        }

        player.sendMessage(Component.text("Good reel! ", NamedTextColor.GREEN)
                .append(Component.text(String.format("%.1fm closer!", PULL_AMOUNT_ON_SUCCESS), NamedTextColor.YELLOW)));
    }

    private void onFailure(@NotNull Player player) {
        System.out.println("Reel FAILURE");
        failCount++;

        // Move target zone
        randomizeTargetZone();

        player.sendMessage(Component.text("Missed! Wait for the marker...", NamedTextColor.RED));
    }

    private void onFishCaught(@NotNull Player player) {
        System.out.println("FISH CAUGHT!");
        player.sendMessage(Component.text("🎣 You caught the fish!", NamedTextColor.GOLD));

        // TODO: Award loot, trigger catch logic
        // fishHookInstance.completeCatch();
    }

    private boolean isInTargetZone() {
        double targetZoneEnd = targetZoneStart + ((double) TARGET_ZONE_SIZE / SLIDER_WIDTH);
        return cursorPosition >= targetZoneStart && cursorPosition <= targetZoneEnd;
    }

    private void randomizeTargetZone() {
        double maxStart = 1.0 - ((double) TARGET_ZONE_SIZE / SLIDER_WIDTH);
        targetZoneStart = ThreadLocalRandom.current().nextDouble(0, maxStart);
    }

    private void randomizeCursorSpeed() {
        cursorSpeed = BASE_CURSOR_SPEED + ThreadLocalRandom.current().nextDouble(-SPEED_VARIANCE, SPEED_VARIANCE);
        cursorSpeed += successCount * 0.005;
        cursorSpeed = Math.min(cursorSpeed, 0.2);
    }

    private Component buildSliderComponent(@NotNull Player player) {
        int cursorIndex = (int) (cursorPosition * (SLIDER_WIDTH - 1));
        int targetStart = (int) (targetZoneStart * SLIDER_WIDTH);
        int targetEnd = targetStart + TARGET_ZONE_SIZE;

        Component result = Component.empty();

        for (int i = 0; i < SLIDER_WIDTH; i++) {
            boolean isTarget = i >= targetStart && i < targetEnd;
            boolean isCursor = i == cursorIndex;

            if (isCursor) {
                TextColor cursorColor = isTarget ? NamedTextColor.GREEN : NamedTextColor.WHITE;
                result = result.append(Component.text(CURSOR_CHAR, cursorColor));
            } else if (isTarget) {
                result = result.append(Component.text(SLIDER_CHAR, NamedTextColor.AQUA));
            } else {
                result = result.append(Component.text(SLIDER_CHAR, NamedTextColor.DARK_GRAY));
            }
        }

        // Add distance indicator
        double distance = rushTask.getDistanceToPlayer(player);
        result = result.append(Component.text(String.format(" %.1fm", distance), NamedTextColor.GRAY));

        // Add remaining time indicator
        long remainingTicks = rushTask.getRemainingTicks();
        double remainingSeconds = remainingTicks / 20.0;
        TextColor timeColor = remainingSeconds <= 2.0 ? NamedTextColor.RED : NamedTextColor.GRAY;
        result = result.append(Component.text(String.format(" (%.1fs)", remainingSeconds), timeColor));

        return result;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player != null) {
            player.sendActionBar(Component.empty());

            // If task ended because rush task ran out of time (not because fish was caught)
            if (reason == CompletionReason.CONDITION_FALSE && rushTask.getRemainingTicks() <= 0) {
                player.sendMessage(Component.text("The fish got away!", NamedTextColor.RED));
            }
        }
    }
}