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
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicReference;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingReelMinigameTask extends AbstractTask implements Listener {

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;
    private final @NotNull FishingBiteRushTask rushTask;

    // ===== Slider Configuration =====
    private static final int SLIDER_WIDTH = 40;
    private static final int TARGET_ZONE_SIZE = 7;
    private static final int PERFECT_ZONE_SIZE = 3;

    // Visual characters
    private static final String SLIDER_CHAR = "▬";
    private static final String CURSOR_CHAR = "◆";
    private static final String TARGET_CHAR = "▬";
    private static final String PERFECT_CHAR = "▰";

    // ===== Speed Configuration =====
    private static final double EASY_SPEED = 0.018;
    private static final double MEDIUM_SPEED = 0.028;
    private static final double HARD_SPEED = 0.04;
    private static final double SPEED_VARIANCE_RATIO = 0.3;
    private static final double MAX_CURSOR_SPEED = 0.10;
    private static final double DIFFICULTY_SCALING_PER_SUCCESS = 0.002;

    // ===== Rewards & Penalties =====
    private static final double PULL_AMOUNT_NORMAL = 1.5;
    private static final double PULL_AMOUNT_PERFECT = 3.0;
    private static final long EXTEND_TICKS_ON_SUCCESS = 30L;
    private static final long EXTEND_TICKS_ON_PERFECT = 50L;
    private static final double CATCH_DISTANCE = 2.5;
    private static final int COMBO_BONUS_THRESHOLD = 3;
    private static final double COMBO_PULL_MULTIPLIER = 1.3;

    // ===== Title Timing =====
    private static final Duration TITLE_FADE_IN = Duration.ofMillis(50);
    private static final Duration TITLE_STAY = Duration.ofMillis(400);
    private static final Duration TITLE_FADE_OUT = Duration.ofMillis(150);

    // ===== State =====
    private double cursorPosition = 0.5;
    private double cursorSpeed;
    private int cursorDirection = 1;
    private double targetZoneStart = 0;

    // ===== Slider Display Timing =====
    private static final Title.Times SLIDER_TITLE_TIMES = Title.Times.times(
            Duration.ZERO,           // No fade in - instant
            Duration.ofMillis(100),  // Short stay - will be refreshed every tick
            Duration.ZERO            // No fade out - next update replaces it
    );

    // Captured click state for latency fix
    private final AtomicReference<Double> capturedClickPosition = new AtomicReference<>(null);

    // Flash state for visual feedback
    private int flashTicksRemaining = 0;
    private TextColor flashColor = null;

    // Statistics & Difficulty
    private int successCount = 0;
    private int failCount = 0;
    private int currentCombo = 0;
    private boolean fishCaught = false;

    // Boss Bar
    private BossBar bossBar;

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
        randomizeCursorSpeed();
        randomizeTargetZone();

        // Initialize boss bar
        bossBar = BossBar.bossBar(
                buildBossBarName(null),
                1.0f,
                BossBar.Color.GREEN,
                BossBar.Overlay.PROGRESS
        );

        // Show boss bar to player
        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player != null) {
            player.showBossBar(bossBar);
        }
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
        updateCursorPosition();

        // === Process captured click (latency fix!) ===
        final Double clickPos = capturedClickPosition.getAndSet(null);
        if (clickPos != null) {
            handleReelAttempt(player, context, clickPos);
        }

        // === Decrement flash timer ===
        if (flashTicksRemaining > 0) {
            flashTicksRemaining--;
            if (flashTicksRemaining == 0) {
                flashColor = null;
            }
        }

        // === Check win condition ===
        final double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            context.cancel();
            onFishCaught(player);
            return;
        }

        // === Update Boss Bar ===
        updateBossBar(player);

        // === Render slider in SUBTITLE (center screen) ===
        sendSliderTitle(player);
    }

    private void sendSliderTitle(@NotNull Player player) {
        // Build the main title - empty or shows brief feedback
        Component mainTitle = Component.empty();

        // If we're in the middle of showing feedback, we handled it in the feedback method
        // Otherwise just show empty main title with slider as subtitle

        player.showTitle(Title.title(
                mainTitle,
                buildSliderComponent(),
                SLIDER_TITLE_TIMES
        ));
    }

    private void updateCursorPosition() {
        cursorPosition += cursorSpeed * cursorDirection;

        if (cursorPosition >= 1.0) {
            cursorPosition = 1.0;
            cursorDirection = -1;
            randomizeCursorSpeed();
        } else if (cursorPosition <= 0.0) {
            cursorPosition = 0.0;
            cursorDirection = 1;
            randomizeCursorSpeed();
        }
    }

    private void updateBossBar(@NotNull Player player) {
        if (bossBar == null) return;

        // Calculate progress based on time remaining
        final long remainingTicks = rushTask.getRemainingTicks();
        final long maxTicks = rushTask.getMaxDuration();
        final float progress = Math.max(0f, Math.min(1f, (float) remainingTicks / maxTicks));

        bossBar.progress(progress);
        bossBar.name(buildBossBarName(player));
        bossBar.color(getBossBarColor(progress, player));
    }

    private Component buildBossBarName(@Nullable Player player) {
        Component name = Component.text("🎣 ", NamedTextColor.AQUA);

        if (player != null) {
            final double distance = rushTask.getDistanceToPlayer(player);

            // Distance with color coding
            TextColor distanceColor = distance <= 5.0 ? NamedTextColor.GREEN :
                    distance <= 10.0 ? NamedTextColor.YELLOW : NamedTextColor.WHITE;

            name = name.append(Component.text("Distance: ", NamedTextColor.GRAY))
                    .append(Component.text(String.format("%.1fm", distance), distanceColor));

            // Time remaining
            final long remainingTicks = rushTask.getRemainingTicks();
            final double remainingSeconds = remainingTicks / 20.0;
            TextColor timeColor = remainingSeconds <= 2.0 ? NamedTextColor.RED :
                    remainingSeconds <= 5.0 ? NamedTextColor.YELLOW : NamedTextColor.GRAY;

            name = name.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("Time: ", NamedTextColor.GRAY))
                    .append(Component.text(String.format("%.1fs", remainingSeconds), timeColor));

            // Combo indicator
            if (currentCombo >= COMBO_BONUS_THRESHOLD) {
                name = name.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                        .append(Component.text("🔥 ", NamedTextColor.GOLD))
                        .append(Component.text(currentCombo + "x COMBO", NamedTextColor.LIGHT_PURPLE)
                                .decorate(TextDecoration.BOLD));
            } else if (currentCombo > 0) {
                name = name.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                        .append(Component.text(currentCombo + "x", NamedTextColor.GRAY));
            }
        } else {
            name = name.append(Component.text("Reeling in...", NamedTextColor.GRAY));
        }

        return name;
    }

    private BossBar.Color getBossBarColor(float progress, @NotNull Player player) {
        final double distance = rushTask.getDistanceToPlayer(player);

        // Priority: low time = red
        if (progress <= 0.2f) {
            return BossBar.Color.RED;
        }

        // Close to catching = green
        if (distance <= 5.0) {
            return BossBar.Color.GREEN;
        }

        // Medium time or distance = yellow
        if (progress <= 0.4f || distance <= 10.0) {
            return BossBar.Color.YELLOW;
        }

        // Good state = green
        return BossBar.Color.GREEN;
    }

    private void handleReelAttempt(@NotNull Player player, @NotNull TaskContext context, double clickPosition) {
        final HitResult hitResult = evaluateHit(clickPosition);

        switch (hitResult) {
            case PERFECT -> onPerfectHit(player, context);
            case SUCCESS -> onSuccess(player, context);
            case MISS -> onFailure(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onReelIn(PlayerFishingReelInEvent event) {
        if (!event.getFishHookInstance().equals(fishHookInstance)) return;

        final Player player = event.getPlayer().getOnlinePlayer();
        if (player == null) return;

        // CRITICAL: Capture cursor position NOW, not next tick!
        capturedClickPosition.set(cursorPosition);
        event.setCancelled(true);

        // Instant audio feedback based on where cursor currently is
        final HitResult predictedResult = evaluateHit(cursorPosition);
        playClickFeedback(player, predictedResult);
    }

    private void playClickFeedback(@NotNull Player player, @NotNull HitResult result) {
        switch (result) {
            case PERFECT -> {
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.6f, 1.5f);
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.2f);
            }
            case SUCCESS -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.2f);
            case MISS -> player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.5f, 0.6f);
        }
    }

    private HitResult evaluateHit(double position) {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double targetZoneEnd = targetZoneStart + zoneSize;

        if (position < targetZoneStart || position > targetZoneEnd) {
            return HitResult.MISS;
        }

        final double perfectSize = (double) PERFECT_ZONE_SIZE / SLIDER_WIDTH;
        final double zoneCenter = targetZoneStart + (zoneSize / 2.0);
        final double perfectStart = zoneCenter - (perfectSize / 2.0);
        final double perfectEnd = zoneCenter + (perfectSize / 2.0);

        if (position >= perfectStart && position <= perfectEnd) {
            return HitResult.PERFECT;
        }

        return HitResult.SUCCESS;
    }

    private void onPerfectHit(@NotNull Player player, @NotNull TaskContext context) {
        successCount++;
        currentCombo++;

        // Visual feedback
        setFlash(NamedTextColor.GOLD, 4);

        // Calculate pull with combo bonus
        double pullAmount = PULL_AMOUNT_PERFECT;
        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            pullAmount *= COMBO_PULL_MULTIPLIER;
        }

        rushTask.pullCloser(player, pullAmount);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + EXTEND_TICKS_ON_PERFECT);

        // Effects
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.3f, 1.8f);

        randomizeTargetZone();
        scaleDifficulty();

        // Check catch
        if (checkCatch(player, context)) return;

        // Title feedback
        showFeedbackTitle(player, HitResult.PERFECT, pullAmount);
    }

    private void onSuccess(@NotNull Player player, @NotNull TaskContext context) {
        successCount++;
        currentCombo++;

        // Visual feedback
        setFlash(NamedTextColor.GREEN, 3);

        double pullAmount = PULL_AMOUNT_NORMAL;
        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            pullAmount *= COMBO_PULL_MULTIPLIER;
        }

        rushTask.pullCloser(player, pullAmount);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + EXTEND_TICKS_ON_SUCCESS);

        randomizeTargetZone();
        scaleDifficulty();

        // Check catch
        if (checkCatch(player, context)) return;

        // Title feedback
        showFeedbackTitle(player, HitResult.SUCCESS, pullAmount);
    }

    private void onFailure(@NotNull Player player) {
        failCount++;
        currentCombo = 0;

        // Visual feedback
        setFlash(NamedTextColor.RED, 3);

        randomizeTargetZone();

        // Title feedback
        showFeedbackTitle(player, HitResult.MISS, 0);
    }

    private void showFeedbackTitle(@NotNull Player player, @NotNull HitResult result, double pullAmount) {
        // Feedback shows in the MAIN title area (above slider)
        // Slider continues in subtitle, uninterrupted

        Component title;

        switch (result) {
            case PERFECT -> {
                Component combo = currentCombo >= COMBO_BONUS_THRESHOLD
                        ? Component.text(String.format(" %dx", currentCombo), NamedTextColor.LIGHT_PURPLE)
                        : Component.empty();

                title = Component.text("★ PERFECT ", NamedTextColor.GOLD).decorate(TextDecoration.BOLD)
                        .append(Component.text(String.format("+%.1fm", pullAmount), NamedTextColor.YELLOW))
                        .append(combo);
            }
            case SUCCESS -> {
                Component combo = currentCombo >= COMBO_BONUS_THRESHOLD
                        ? Component.text(String.format(" %dx", currentCombo), NamedTextColor.LIGHT_PURPLE)
                        : Component.empty();

                title = Component.text("Good! ", NamedTextColor.GREEN)
                        .append(Component.text(String.format("+%.1fm", pullAmount), NamedTextColor.YELLOW))
                        .append(combo);
            }
            case MISS -> {
                title = Component.text("Miss!", NamedTextColor.RED);
            }
            default -> {
                return;
            }
        }

        // Show feedback in main title, slider stays in subtitle
        final Title.Times feedbackTimes = Title.Times.times(
                Duration.ZERO,
                Duration.ofMillis(600),  // Feedback visible for 600ms
                Duration.ofMillis(200)
        );

        player.showTitle(Title.title(
                title,
                buildSliderComponent(),  // Slider always in subtitle
                feedbackTimes
        ));
    }

    private boolean checkCatch(@NotNull Player player, @NotNull TaskContext context) {
        final double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            context.cancel();
            onFishCaught(player);
            return true;
        }
        return false;
    }

    private void onFishCaught(@NotNull Player player) {
        fishCaught = true;

        // Celebration effects
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        player.playSound(player.getLocation(), Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 0.8f, 1.2f);

        // Build catch message with stats
        Component message = Component.text("🎣 ", NamedTextColor.GOLD)
                .append(Component.text("You caught the fish!", NamedTextColor.GREEN));

        if (successCount > 0) {
            int accuracy = (int) ((successCount / (double) (successCount + failCount)) * 100);
            message = message.append(Component.text(String.format(" (%d%% accuracy)", accuracy), NamedTextColor.GRAY));
        }

        player.sendMessage(message);

        // Show victory title
        final Title.Times times = Title.Times.times(
                Duration.ofMillis(100),
                Duration.ofMillis(1500),
                Duration.ofMillis(500)
        );

        player.showTitle(Title.title(
                Component.text("🎣 CAUGHT!", NamedTextColor.GOLD).decorate(TextDecoration.BOLD),
                Component.text("Nice catch!", NamedTextColor.GREEN),
                times
        ));

        // TODO: Award loot, trigger catch logic
        // fishHookInstance.completeCatch();
    }

    private void setFlash(@NotNull TextColor color, int ticks) {
        this.flashColor = color;
        this.flashTicksRemaining = ticks;
    }

    private void randomizeTargetZone() {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double maxStart = 1.0 - zoneSize;

        double newStart;
        int attempts = 0;
        do {
            newStart = ThreadLocalRandom.current().nextDouble(0.05, maxStart - 0.05);
            attempts++;
        } while (attempts < 10 && Math.abs(newStart + (zoneSize / 2) - cursorPosition) < 0.2);

        targetZoneStart = newStart;
    }

    private double getBaseCursorSpeed() {
        return switch (floatHookTask.getLiquidType()) {
            case WATER -> EASY_SPEED;
            case LAVA -> HARD_SPEED;
            default -> MEDIUM_SPEED;
        };
    }

    private void randomizeCursorSpeed() {
        final double baseSpeed = getBaseCursorSpeed();
        final double variance = baseSpeed * SPEED_VARIANCE_RATIO;

        cursorSpeed = baseSpeed + ThreadLocalRandom.current().nextDouble(-variance, variance);
        cursorSpeed += successCount * DIFFICULTY_SCALING_PER_SUCCESS;
        cursorSpeed = Math.max(0.01, Math.min(cursorSpeed, MAX_CURSOR_SPEED));
    }

    private void scaleDifficulty() {
        cursorSpeed = Math.min(cursorSpeed + DIFFICULTY_SCALING_PER_SUCCESS, MAX_CURSOR_SPEED);
    }

    private Component buildSliderComponent() {
        final int cursorIndex = (int) (cursorPosition * (SLIDER_WIDTH - 1));
        final int targetStart = (int) (targetZoneStart * SLIDER_WIDTH);
        final int targetEnd = targetStart + TARGET_ZONE_SIZE;

        final int perfectStart = targetStart + (TARGET_ZONE_SIZE - PERFECT_ZONE_SIZE) / 2;
        final int perfectEnd = perfectStart + PERFECT_ZONE_SIZE;

        Component slider = Component.text("[", NamedTextColor.DARK_GRAY);

        for (int i = 0; i < SLIDER_WIDTH; i++) {
            final boolean isTarget = i >= targetStart && i < targetEnd;
            final boolean isPerfect = i >= perfectStart && i < perfectEnd;
            final boolean isCursor = i == cursorIndex;

            if (isCursor) {
                TextColor cursorColor;
                if (flashColor != null) {
                    cursorColor = flashColor;
                } else if (isPerfect) {
                    cursorColor = NamedTextColor.GOLD;
                } else if (isTarget) {
                    cursorColor = NamedTextColor.GREEN;
                } else {
                    cursorColor = NamedTextColor.WHITE;
                }
                slider = slider.append(Component.text(CURSOR_CHAR, cursorColor));
            } else if (isPerfect) {
                slider = slider.append(Component.text(PERFECT_CHAR, NamedTextColor.GOLD));
            } else if (isTarget) {
                slider = slider.append(Component.text(TARGET_CHAR, NamedTextColor.GREEN));
            } else {
                slider = slider.append(Component.text(SLIDER_CHAR, NamedTextColor.DARK_GRAY));
            }
        }

        slider = slider.append(Component.text("]", NamedTextColor.DARK_GRAY));

        return slider;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        INSTANCE.unregisterListener(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();

        // Clean up boss bar
        if (bossBar != null && player != null) {
            player.hideBossBar(bossBar);
            bossBar = null;
        }

        if (player == null) return;

        player.sendActionBar(Component.empty());
        // Clear the title/subtitle display
        player.clearTitle();

        // Only show "got away" if we didn't catch the fish
        if (!fishCaught && reason == CompletionReason.CONDITION_FALSE && rushTask.getRemainingTicks() <= 0) {
            player.playSound(player.getLocation(), Sound.ENTITY_FISH_SWIM, 1.0f, 0.8f);
            player.sendMessage(Component.text("The fish got away!", NamedTextColor.RED));

            // Show escape title
            final Title.Times times = Title.Times.times(
                    Duration.ofMillis(50),
                    Duration.ofMillis(1000),
                    Duration.ofMillis(300)
            );

            player.showTitle(Title.title(
                    Component.text("Escaped!", NamedTextColor.RED),
                    Component.text("The fish got away...", NamedTextColor.GRAY),
                    times
            ));

            fishHookInstance.killHook();
        }
    }

    // ===== Inner Types =====

    private enum HitResult {
        PERFECT,
        SUCCESS,
        MISS
    }
}