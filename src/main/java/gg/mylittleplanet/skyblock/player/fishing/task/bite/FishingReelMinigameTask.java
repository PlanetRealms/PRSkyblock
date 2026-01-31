package gg.mylittleplanet.skyblock.player.fishing.task.bite;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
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
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingReelMinigameTask extends AbstractTask implements Listener {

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
    private static final double BASE_CURSOR_SPEED = 0.01;

    // Variable speed by difficulty/fish type
    private static final double EASY_SPEED = 0.001;
    private static final double MEDIUM_SPEED = 0.005;
    private static final double HARD_SPEED = 0.01;
    private static final double SPEED_VARIANCE = 0.015;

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
        INSTANCE.registerListener(this);
        this.randomizeCursorSpeed();
        this.randomizeTargetZone();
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
            this.randomizeCursorSpeed();
        } else if (cursorPosition <= 0.0) {
            cursorPosition = 0.0;
            cursorDirection = 1;
            this.randomizeCursorSpeed();
        }

        // === Check for reel attempt ===
        if (reelAttempted) {
            reelAttempted = false;
            this.handleReelAttempt(player, context);
        }

        // === Check win condition ===
        final double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            System.out.println("FISH CAUGHT BY DISTANCE!");
            context.cancel();
            this.onFishCaught(player);
            return;
        }

        // === Render action bar ===
        player.sendActionBar(buildSliderComponent(player, null));
    }

    private void handleReelAttempt(@NotNull Player player, @NotNull TaskContext context) {
        final boolean inTargetZone = isInTargetZone();

        if (inTargetZone)
            this.onSuccess(player, context);
        else
            this.onFailure(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onReelIn(PlayerFishingReelInEvent event) {
        System.out.println("REEL IN EVENT");
        if (!event.getFishHookInstance().equals(fishHookInstance)) return;

        final Player player = event.getPlayer().getOnlinePlayer();
        this.reelAttempted = true;
        event.setCancelled(true);

        // INSTANT FEEDBACK: flash immediately + sound
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.3f,
                isInTargetZone() ? 1.2f : 0.8f);
    }

    private void onSuccess(@NotNull Player player, @NotNull TaskContext context) {
        System.out.println("Reel SUCCESS");
        successCount++;

        player.sendActionBar(buildSliderComponent(player, NamedTextColor.GREEN));

        // Pull fish closer
        rushTask.pullCloser(player, PULL_AMOUNT_ON_SUCCESS);

        // Extend rush duration so player has more time
        rushTask.setMaxDuration(rushTask.getMaxDuration() + EXTEND_TICKS_ON_SUCCESS);

        // Move target zone and increase difficulty slightly
        this.randomizeTargetZone();
        cursorSpeed = Math.min(BASE_CURSOR_SPEED + (successCount * 0.01), 0.18);

        // Check if caught after pulling
        final double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            System.out.println("FISH CAUGHT BY SUCCESS!");
            context.cancel();
            this.onFishCaught(player);
            return;
        }

        player.sendMessage(Component.text("Good reel! ", NamedTextColor.GREEN)
                .append(Component.text(String.format("%.1fm closer!", PULL_AMOUNT_ON_SUCCESS), NamedTextColor.YELLOW)));
    }

    private void onFailure(@NotNull Player player) {
        System.out.println("Reel FAILURE");
        failCount++;

        player.sendActionBar(buildSliderComponent(player, NamedTextColor.RED));

        // Move target zone
        this.randomizeTargetZone();

        player.sendMessage(Component.text("Missed! Wait for the marker...", NamedTextColor.RED));
    }

    private void onFishCaught(@NotNull Player player) {
        System.out.println("FISH CAUGHT!");
        player.sendMessage(Component.text("🎣 You caught the fish!", NamedTextColor.GOLD));

        // TODO: Award loot, trigger catch logic
        // fishHookInstance.completeCatch();
    }

    private boolean isInTargetZone() {
        final double targetZoneEnd = targetZoneStart + ((double) TARGET_ZONE_SIZE / SLIDER_WIDTH);
        return cursorPosition >= targetZoneStart && cursorPosition <= targetZoneEnd;
    }

    private void randomizeTargetZone() {
        final double maxStart = 1.0 - ((double) TARGET_ZONE_SIZE / SLIDER_WIDTH);
        targetZoneStart = ThreadLocalRandom.current().nextDouble(0, maxStart);
    }

    private double getBaseCursorSpeed() {
        // Example: easier for water, harder for lava
        // Or scale by successCount, fish rarity, etc.
        return switch (floatHookTask.getLiquidType()) {
            case WATER -> {
                System.out.println("EASY SPEED");
                yield EASY_SPEED;
            }
            case LAVA -> {
                System.out.println("HARD SPEED");
                yield HARD_SPEED;
            }
            default -> {
                System.out.println("MEDIUM SPEED");
                yield MEDIUM_SPEED;
            }
        };
    }

    private void randomizeCursorSpeed() {
        cursorSpeed = getBaseCursorSpeed() + ThreadLocalRandom.current().nextDouble(-SPEED_VARIANCE, SPEED_VARIANCE);
        cursorSpeed += successCount * 0.003;  // Gradually harder
        cursorSpeed = Math.min(cursorSpeed, 0.12);  // Max cap
    }

    private Component buildSliderComponent(@NotNull Player player, @Nullable TextColor cursorFlash) {
        final int cursorIndex = (int) (cursorPosition * (SLIDER_WIDTH - 1));
        final int targetStart = (int) (targetZoneStart * SLIDER_WIDTH);
        final int targetEnd = targetStart + TARGET_ZONE_SIZE;

        Component result = Component.empty();

        for (int i = 0; i < SLIDER_WIDTH; i++) {
            final boolean isTarget = i >= targetStart && i < targetEnd;
            final boolean isCursor = i == cursorIndex;

            if (isCursor && cursorFlash != null) {
                // FLASHING cursor on right-click
                result = result.append(Component.text(CURSOR_CHAR, cursorFlash));
            } else if (isCursor) {
                // Normal cursor - green if in target, else white
                TextColor cursorColor = isTarget ? NamedTextColor.GREEN : NamedTextColor.WHITE;
                result = result.append(Component.text(CURSOR_CHAR, cursorColor));
            } else if (isTarget) {
                // GLOWING TARGET ZONE - bright green background effect
                result = result.append(Component.text(SLIDER_CHAR, NamedTextColor.GREEN));
            } else {
                result = result.append(Component.text(SLIDER_CHAR, NamedTextColor.DARK_GRAY));
            }
        }

        // Distance + time (unchanged)
        final double distance = rushTask.getDistanceToPlayer(player);
        result = result.append(Component.text(String.format(" %.1fm", distance), NamedTextColor.GRAY));

        final long remainingTicks = rushTask.getRemainingTicks();
        final double remainingSeconds = remainingTicks / 20.0;
        final TextColor timeColor = remainingSeconds <= 2.0 ? NamedTextColor.RED : NamedTextColor.GRAY;
        result = result.append(Component.text(String.format(" (%.1fs)", remainingSeconds), timeColor));

        return result;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        INSTANCE.unregisterListener(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();

        // FIXME sure??
        if (player == null) return;
        player.sendActionBar(Component.empty());

        // If task ended because rush task ran out of time (not because fish was caught)
        if (reason == CompletionReason.CONDITION_FALSE && rushTask.getRemainingTicks() <= 0) {
            player.sendMessage(Component.text("The fish got away!", NamedTextColor.RED));
            fishHookInstance.killHook();
        }
    }
}