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

    // Captured click state for latency fix
    private final AtomicReference<Double> capturedClickPosition = new AtomicReference<>(null);

    // Flash state for visual feedback
    private int flashTicksRemaining = 0;
    private BossBar.Color flashColor = null;

    // Statistics & Difficulty
    private int successCount = 0;
    private int failCount = 0;
    private int currentCombo = 0;
    private boolean fishCaught = false;

    // Boss Bars
    private BossBar progressBar;  // Shows distance, time, combo
    private BossBar sliderBar;    // Shows the actual slider


    // ===== Slider Visual Configuration =====
    private static final int SLIDER_SEGMENTS = 32; // Adjust this to match boss bar width
    private static final String SEGMENT_EMPTY = "᠁"; // Mongolian ellipsis - very thin, subtle
    private static final String SEGMENT_ZONE = "┃";  // Box drawing vertical - clean look
    private static final String SEGMENT_PERFECT = "█"; // Full block for perfect zone

    private void updateSliderBar() {
        if (sliderBar == null) return;

        // Cursor position directly maps to boss bar progress (0.0 - 1.0)
        sliderBar.progress((float) Math.clamp(cursorPosition, 0.0, 1.0));
        sliderBar.name(buildSliderTitle());

        // Boss bar color matches the zone state
        if (flashColor != null) {
            sliderBar.color(flashColor);
        } else if (isInPerfectZone(cursorPosition)) {
            sliderBar.color(BossBar.Color.YELLOW);
        } else if (isInTargetZone(cursorPosition)) {
            sliderBar.color(BossBar.Color.GREEN);
        } else {
            sliderBar.color(BossBar.Color.WHITE);
        }
    }

    private Component buildSliderTitle() {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double targetZoneEnd = targetZoneStart + zoneSize;

        final double perfectSize = (double) PERFECT_ZONE_SIZE / SLIDER_WIDTH;
        final double zoneCenter = targetZoneStart + (zoneSize / 2.0);
        final double perfectStart = zoneCenter - (perfectSize / 2.0);
        final double perfectEnd = zoneCenter + (perfectSize / 2.0);

        // Calculate segment indices
        final int zoneStartIdx = (int) (targetZoneStart * SLIDER_SEGMENTS);
        final int zoneEndIdx = (int) (targetZoneEnd * SLIDER_SEGMENTS);
        final int perfectStartIdx = (int) (perfectStart * SLIDER_SEGMENTS);
        final int perfectEndIdx = (int) (perfectEnd * SLIDER_SEGMENTS);

        Component title = Component.empty();

        for (int i = 0; i < SLIDER_SEGMENTS; i++) {
            String segment;
            TextColor color;

            if (i >= perfectStartIdx && i < perfectEndIdx) {
                segment = SEGMENT_PERFECT;
                color = NamedTextColor.GOLD;
            } else if (i >= zoneStartIdx && i < zoneEndIdx) {
                segment = SEGMENT_ZONE;
                color = NamedTextColor.GREEN;
            } else {
                segment = SEGMENT_EMPTY;
                color = NamedTextColor.DARK_GRAY;
            }

            title = title.append(Component.text(segment, color));
        }

        return title;
    }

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

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) return;

        // Initialize progress boss bar (top bar - shows stats)
        progressBar = BossBar.bossBar(
                buildProgressBarName(null),
                1.0f,
                BossBar.Color.GREEN,
                BossBar.Overlay.PROGRESS
        );

        // Initialize slider boss bar (bottom bar - the actual slider)
        sliderBar = BossBar.bossBar(
                buildSliderTitle(),
                (float) cursorPosition,
                BossBar.Color.WHITE,
                BossBar.Overlay.PROGRESS
        );

        // Show both boss bars to player (slider first so it appears below progress)
        player.showBossBar(sliderBar);
        player.showBossBar(progressBar);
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

        // === Update Boss Bars ===
        updateProgressBar(player);
        updateSliderBar();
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

    private void updateProgressBar(@NotNull Player player) {
        if (progressBar == null) return;

        // Calculate progress based on time remaining
        final long remainingTicks = rushTask.getRemainingTicks();
        final long maxTicks = rushTask.getMaxDuration();
        final float progress = Math.max(0f, Math.min(1f, (float) remainingTicks / maxTicks));

        progressBar.progress(progress);
        progressBar.name(buildProgressBarName(player));
        progressBar.color(getProgressBarColor(progress, player));
    }

    private boolean isInTargetZone(double position) {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double targetZoneEnd = targetZoneStart + zoneSize;
        return position >= targetZoneStart && position <= targetZoneEnd;
    }

    private boolean isInPerfectZone(double position) {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double perfectSize = (double) PERFECT_ZONE_SIZE / SLIDER_WIDTH;
        final double zoneCenter = targetZoneStart + (zoneSize / 2.0);
        final double perfectStart = zoneCenter - (perfectSize / 2.0);
        final double perfectEnd = zoneCenter + (perfectSize / 2.0);
        return position >= perfectStart && position <= perfectEnd;
    }

    private Component buildProgressBarName(@Nullable Player player) {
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

    private BossBar.Color getProgressBarColor(float progress, @NotNull Player player) {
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
        if (!event.getFishHookInstance().equals(fishHookInstance)) {
            return;
        }

        // Capture the cursor position at the moment of click (latency fix)
        capturedClickPosition.set(cursorPosition);
        event.setCancelled(true);
    }

    private HitResult evaluateHit(double position) {
        if (isInPerfectZone(position)) {
            return HitResult.PERFECT;
        } else if (isInTargetZone(position)) {
            return HitResult.SUCCESS;
        } else {
            return HitResult.MISS;
        }
    }

    private void onPerfectHit(@NotNull Player player, @NotNull TaskContext context) {
        successCount++;
        currentCombo++;

        double pullAmount = PULL_AMOUNT_PERFECT;
        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            pullAmount *= COMBO_PULL_MULTIPLIER;
        }

        rushTask.pullCloser(player, pullAmount);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + EXTEND_TICKS_ON_PERFECT);

        // Visual feedback
        flashColor = BossBar.Color.YELLOW;
        flashTicksRemaining = 5;

        showFeedbackTitle(player, HitResult.PERFECT, pullAmount);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);

        // Increase difficulty
        increaseDifficulty();
        randomizeTargetZone();
    }

    private void onSuccess(@NotNull Player player, @NotNull TaskContext context) {
        successCount++;
        currentCombo++;

        double pullAmount = PULL_AMOUNT_NORMAL;
        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            pullAmount *= COMBO_PULL_MULTIPLIER;
        }

        rushTask.pullCloser(player, pullAmount);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + EXTEND_TICKS_ON_SUCCESS);

        // Visual feedback
        flashColor = BossBar.Color.GREEN;
        flashTicksRemaining = 4;

        showFeedbackTitle(player, HitResult.SUCCESS, pullAmount);
        player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.2f);

        // Slight difficulty increase
        increaseDifficulty();
        randomizeTargetZone();
    }

    private void onFailure(@NotNull Player player) {
        failCount++;
        currentCombo = 0;

        // Visual feedback
        flashColor = BossBar.Color.RED;
        flashTicksRemaining = 5;

        showFeedbackTitle(player, HitResult.MISS, 0);
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);

        // Reset difficulty slightly on miss
        decreaseDifficulty();
        randomizeTargetZone();
    }

    private void showFeedbackTitle(@NotNull Player player, @NotNull HitResult result, double pullAmount) {
        Component title;
        Component subtitle = Component.empty();

        switch (result) {
            case PERFECT -> {
                Component comboText = currentCombo >= COMBO_BONUS_THRESHOLD
                        ? Component.text(" " + currentCombo + "x", NamedTextColor.LIGHT_PURPLE).decorate(TextDecoration.BOLD)
                        : Component.empty();

                title = Component.text("★ PERFECT ★", NamedTextColor.GOLD).decorate(TextDecoration.BOLD);
                subtitle = Component.text("+" + String.format("%.1f", pullAmount) + "m", NamedTextColor.YELLOW)
                        .append(comboText);
            }
            case SUCCESS -> {
                Component comboText = currentCombo >= COMBO_BONUS_THRESHOLD
                        ? Component.text(" " + currentCombo + "x", NamedTextColor.LIGHT_PURPLE)
                        : Component.empty();

                title = Component.text("Good!", NamedTextColor.GREEN);
                subtitle = Component.text("+" + String.format("%.1f", pullAmount) + "m", NamedTextColor.YELLOW)
                        .append(comboText);
            }
            case MISS -> {
                title = Component.text("✗ Miss!", NamedTextColor.RED);
            }
            default -> {
                return;
            }
        }

        final Title.Times times = Title.Times.times(TITLE_FADE_IN, TITLE_STAY, TITLE_FADE_OUT);
        player.showTitle(Title.title(title, subtitle, times));
    }

    private void randomizeCursorSpeed() {
        final double baseSpeed = getBaseSpeedForDifficulty();
        final double variance = baseSpeed * SPEED_VARIANCE_RATIO;
        final double randomVariance = (ThreadLocalRandom.current().nextDouble() * 2 - 1) * variance;
        cursorSpeed = Math.min(baseSpeed + randomVariance, MAX_CURSOR_SPEED);
    }

    private double getBaseSpeedForDifficulty() {
        // Scale speed based on success count
        final double difficultyBonus = successCount * DIFFICULTY_SCALING_PER_SUCCESS;
        return Math.min(EASY_SPEED + difficultyBonus, HARD_SPEED);
    }

    private void randomizeTargetZone() {
        final double zoneSize = (double) TARGET_ZONE_SIZE / SLIDER_WIDTH;
        final double maxStart = 1.0 - zoneSize;
        targetZoneStart = ThreadLocalRandom.current().nextDouble() * maxStart;
    }

    private void increaseDifficulty() {
        // Difficulty naturally increases via successCount in getBaseSpeedForDifficulty()
    }

    private void decreaseDifficulty() {
        // Reduce effective difficulty by decrementing success count slightly
        if (successCount > 0) {
            successCount = Math.max(0, successCount - 2);
        }
    }

    private void onFishCaught(@NotNull Player player) {
        fishCaught = true;

        // Victory feedback
        player.showTitle(Title.title(
                Component.text("🎣 CAUGHT!", NamedTextColor.GOLD).decorate(TextDecoration.BOLD),
                Component.text("Excellent fishing!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(2), Duration.ofMillis(500))
        ));

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);

        // TODO: Award the catch here or signal to parent task
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        // Unregister listener
        PlayerFishingReelInEvent.getHandlerList().unregister(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player != null) {
            // Remove boss bars
            if (progressBar != null) {
                player.hideBossBar(progressBar);
                progressBar = null;
            }
            if (sliderBar != null) {
                player.hideBossBar(sliderBar);
                sliderBar = null;
            }

            // Clear any lingering titles
            player.clearTitle();

            // If fish wasn't caught, show failure message
            if (!fishCaught) {
                player.showTitle(Title.title(
                        Component.text("Fish Escaped!", NamedTextColor.RED),
                        Component.text("Better luck next time", NamedTextColor.GRAY),
                        Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(1), Duration.ofMillis(500))
                ));
                player.playSound(player.getLocation(), Sound.ENTITY_FISH_SWIM, 1.0f, 0.8f);
            }
        }
    }

    private enum HitResult {
        PERFECT,
        SUCCESS,
        MISS
    }
}