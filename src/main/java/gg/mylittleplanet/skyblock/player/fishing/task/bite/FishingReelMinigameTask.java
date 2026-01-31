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
    private static final double SPEED_VARIANCE_RATIO = 0.3; // 30% variance of base speed
    private static final double MAX_CURSOR_SPEED = 0.10;
    private static final double DIFFICULTY_SCALING_PER_SUCCESS = 0.002;

    // ===== Rewards & Penalties =====
    private static final double PULL_AMOUNT_NORMAL = 0.6;
    private static final double PULL_AMOUNT_PERFECT = 1.2;
    private static final long EXTEND_TICKS_ON_SUCCESS = 30L;
    private static final long EXTEND_TICKS_ON_PERFECT = 50L;
    private static final double CATCH_DISTANCE = 2.5;
    private static final int COMBO_BONUS_THRESHOLD = 3;
    private static final double COMBO_PULL_MULTIPLIER = 1.25;

    // ===== State =====
    private double cursorPosition = 0.5; // Start in middle
    private double cursorSpeed;
    private int cursorDirection = 1;
    private double targetZoneStart = 0;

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

        // === Render action bar ===
        player.sendActionBar(buildSliderComponent(player));
    }

    private void updateCursorPosition() {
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

        // Check if in target zone at all
        if (position < targetZoneStart || position > targetZoneEnd) {
            return HitResult.MISS;
        }

        // Check for perfect hit (center of target zone)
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

        // Message
        Component message = Component.text("★ PERFECT! ", NamedTextColor.GOLD)
                .append(Component.text(String.format("+%.1fm", pullAmount), NamedTextColor.YELLOW));

        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            message = message.append(Component.text(String.format(" [%dx COMBO]", currentCombo), NamedTextColor.LIGHT_PURPLE));
        }

        player.sendMessage(message);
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

        Component message = Component.text("Good reel! ", NamedTextColor.GREEN)
                .append(Component.text(String.format("+%.1fm", pullAmount), NamedTextColor.YELLOW));

        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            message = message.append(Component.text(String.format(" [%dx COMBO]", currentCombo), NamedTextColor.LIGHT_PURPLE));
        }

        player.sendMessage(message);
    }

    private void onFailure(@NotNull Player player) {
        failCount++;
        currentCombo = 0; // Reset combo

        // Visual feedback
        setFlash(NamedTextColor.RED, 3);

        randomizeTargetZone();

        player.sendMessage(Component.text("Miss! ", NamedTextColor.RED)
                .append(Component.text("Wait for the target zone...", NamedTextColor.GRAY)));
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

        // Avoid spawning too close to current cursor position to give player time to react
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
        // Gradually increase speed with successes
        cursorSpeed = Math.min(cursorSpeed + DIFFICULTY_SCALING_PER_SUCCESS, MAX_CURSOR_SPEED);
    }

    private Component buildSliderComponent(@NotNull Player player) {
        final int cursorIndex = (int) (cursorPosition * (SLIDER_WIDTH - 1));
        final int targetStart = (int) (targetZoneStart * SLIDER_WIDTH);
        final int targetEnd = targetStart + TARGET_ZONE_SIZE;

        // Calculate perfect zone indices (center of target)
        final int perfectStart = targetStart + (TARGET_ZONE_SIZE - PERFECT_ZONE_SIZE) / 2;
        final int perfectEnd = perfectStart + PERFECT_ZONE_SIZE;

        Component slider = Component.text("[", NamedTextColor.DARK_GRAY);

        for (int i = 0; i < SLIDER_WIDTH; i++) {
            final boolean isTarget = i >= targetStart && i < targetEnd;
            final boolean isPerfect = i >= perfectStart && i < perfectEnd;
            final boolean isCursor = i == cursorIndex;

            if (isCursor) {
                // Cursor rendering with flash support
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
                // Perfect zone - gold/yellow
                slider = slider.append(Component.text(PERFECT_CHAR, NamedTextColor.GOLD));
            } else if (isTarget) {
                // Target zone - green
                slider = slider.append(Component.text(TARGET_CHAR, NamedTextColor.GREEN));
            } else {
                // Empty slider
                slider = slider.append(Component.text(SLIDER_CHAR, NamedTextColor.DARK_GRAY));
            }
        }

        slider = slider.append(Component.text("]", NamedTextColor.DARK_GRAY));

        // Distance indicator
        final double distance = rushTask.getDistanceToPlayer(player);
        TextColor distanceColor = distance <= 5.0 ? NamedTextColor.GREEN :
                distance <= 10.0 ? NamedTextColor.YELLOW : NamedTextColor.WHITE;
        slider = slider.append(Component.text(String.format(" %.1fm", distance), distanceColor));

        // Time remaining
        final long remainingTicks = rushTask.getRemainingTicks();
        final double remainingSeconds = remainingTicks / 20.0;
        TextColor timeColor;
        if (remainingSeconds <= 2.0) {
            timeColor = NamedTextColor.RED;
        } else if (remainingSeconds <= 5.0) {
            timeColor = NamedTextColor.YELLOW;
        } else {
            timeColor = NamedTextColor.GRAY;
        }
        slider = slider.append(Component.text(String.format(" %.1fs", remainingSeconds), timeColor));

        // Combo indicator
        if (currentCombo >= COMBO_BONUS_THRESHOLD) {
            slider = slider.append(Component.text(String.format(" 🔥%d", currentCombo), NamedTextColor.LIGHT_PURPLE));
        }

        return slider;
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        INSTANCE.unregisterListener(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) return;

        player.sendActionBar(Component.empty());

        // Only show "got away" if we didn't catch the fish
        if (!fishCaught && reason == CompletionReason.CONDITION_FALSE && rushTask.getRemainingTicks() <= 0) {
            player.playSound(player.getLocation(), Sound.ENTITY_FISH_SWIM, 1.0f, 0.8f);
            player.sendMessage(Component.text("The fish got away!", NamedTextColor.RED));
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