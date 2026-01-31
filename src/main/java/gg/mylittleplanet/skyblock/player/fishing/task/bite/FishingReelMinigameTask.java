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
import net.kyori.adventure.text.TextComponent;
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
    private static final int SLIDER_SEGMENTS = 21;
    private static final int TARGET_ZONE_SEGMENTS = 7;
    private static final int PERFECT_ZONE_SEGMENTS = 3;

    // ===== Cursor Speed =====
    private static final double CURSOR_BASE_SPEED = 0.02;
    private static final double CURSOR_MAX_SPEED = 0.045;
    private static final double SPEED_SCALING_PER_SUCCESS = 0.0015;

    // ===== Successful pulls bonuses =====
    private static final double PULL_NORMAL = 1.5;
    private static final double PULL_PERFECT = 3.0;
    private static final long TIME_EXTEND_NORMAL = 30L;
    private static final long TIME_EXTEND_PERFECT = 50L;
    private static final double CATCH_DISTANCE = 2.5;

    // ===== Combo =====
    private static final int COMBO_THRESHOLD = 3;
    private static final double COMBO_MULTIPLIER = 1.3;

    // ===== Colors =====
    private static final TextColor COLOR_EMPTY = TextColor.color(50, 50, 50);
    private static final TextColor COLOR_ZONE = TextColor.color(85, 255, 85);
    private static final TextColor COLOR_PERFECT = TextColor.color(255, 200, 0);

    // ===== Cursor State =====
    private double cursorPosition = 0.5;
    private int cursorDirection = 1;
    private double cursorSpeed = CURSOR_BASE_SPEED;

    private ZoneState currentZone;

    // ===== Click Handling =====
    private final AtomicReference<Double> capturedClickPosition = new AtomicReference<>(null);

    // ===== Flash Feedback =====
    private BossBar.Color flashColor = null;
    private int flashTicksRemaining = 0;

    // ===== Statistics =====
    private int successCount = 0;
    private int currentCombo = 0;
    private boolean fishCaught = false;

    // ===== Boss Bars =====
    private BossBar progressBar;
    private BossBar sliderBar;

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

        this.randomizeSpeed();
        this.randomizeZone();

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) {
            context.cancel();
            return;
        }

        this.progressBar = BossBar.bossBar(
                this.buildProgressBarTitle(player),
                1.0f,
                BossBar.Color.GREEN,
                BossBar.Overlay.PROGRESS
        );

        this.sliderBar = BossBar.bossBar(
                this.buildSliderTitle(),
                (float) cursorPosition,
                BossBar.Color.WHITE,
                BossBar.Overlay.PROGRESS
        );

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

        this.updateCursor();

        final Double clickPos = capturedClickPosition.getAndSet(null);
        if (clickPos != null)
            this.handleClick(player, context, clickPos);

        if (flashTicksRemaining > 0) {
            flashTicksRemaining--;
            if (flashTicksRemaining == 0) {
                flashColor = null;
            }
        }

        final double distance = rushTask.getDistanceToPlayer(player);
        if (distance <= CATCH_DISTANCE) {
            context.cancel();
            this.onFishCaught(player);
            return;
        }

        this.updateProgressBar(player);
        this.updateSliderBar();
    }

    private void updateCursor() {
        cursorPosition += cursorSpeed * cursorDirection;

        if (cursorPosition >= 1.0) {
            cursorPosition = 1.0;
            cursorDirection = -1;
            this.randomizeSpeed();
        } else if (cursorPosition <= 0.0) {
            cursorPosition = 0.0;
            cursorDirection = 1;
            this.randomizeSpeed();
        }
    }

    private void updateProgressBar(@NotNull Player player) {
        if (progressBar == null) return;

        final long remainingTicks = rushTask.getRemainingTicks();
        final long maxTicks = rushTask.getMaxDuration();
        final float progress = Math.clamp((float) remainingTicks / maxTicks, 0f, 1f);

        progressBar.progress(progress);
        progressBar.name(buildProgressBarTitle(player));
        progressBar.color(progress <= 0.2f ? BossBar.Color.RED :
                progress <= 0.4f ? BossBar.Color.YELLOW : BossBar.Color.GREEN);
    }

    private void updateSliderBar() {
        if (sliderBar == null) return;

        sliderBar.progress((float) Math.clamp(cursorPosition, 0.0, 1.0));
        sliderBar.name(this.buildSliderTitle());

        if (flashColor != null)
            sliderBar.color(flashColor);
        else if (currentZone.containsPerfect(cursorPosition))
            sliderBar.color(BossBar.Color.YELLOW);
        else if (currentZone.containsTarget(cursorPosition))
            sliderBar.color(BossBar.Color.GREEN);
        else
            sliderBar.color(BossBar.Color.WHITE);
    }

    private Component buildSliderTitle() {
        final double zoneSize = (double) TARGET_ZONE_SEGMENTS / SLIDER_SEGMENTS;
        final double targetZoneStart = currentZone.targetStart;
        final double targetZoneEnd = targetZoneStart + zoneSize;

        final double perfectSize = (double) PERFECT_ZONE_SEGMENTS / SLIDER_SEGMENTS;
        final double zoneCenter = targetZoneStart + (zoneSize / 2.0);
        final double perfectStart = zoneCenter - (perfectSize / 2.0);
        final double perfectEnd = zoneCenter + (perfectSize / 2.0);

        final int zoneStartIdx = (int) (targetZoneStart * SLIDER_SEGMENTS);
        final int zoneEndIdx = (int) (targetZoneEnd * SLIDER_SEGMENTS);
        final int perfectStartIdx = (int) (perfectStart * SLIDER_SEGMENTS);
        final int perfectEndIdx = (int) (perfectEnd * SLIDER_SEGMENTS);

        TextComponent.Builder builder = Component.text();

        for (int i = 0; i < SLIDER_SEGMENTS; i++) {
            TextColor color;

            if (i >= perfectStartIdx && i < perfectEndIdx)
                color = COLOR_PERFECT;
            else if (i >= zoneStartIdx && i < zoneEndIdx)
                color = COLOR_ZONE;
            else
                color = COLOR_EMPTY;

            builder.append(Component.text("█", color));
        }

        return builder.build();
    }

    private Component buildProgressBarTitle(@NotNull Player player) {
        final double distance = rushTask.getDistanceToPlayer(player);
        final double remainingSeconds = rushTask.getRemainingTicks() / 20.0;

        final TextColor distanceColor = distance <= 5.0
                ? NamedTextColor.GREEN
                : distance <= 10.0 ? NamedTextColor.YELLOW : NamedTextColor.WHITE;

        final TextColor timeColor = remainingSeconds <= 2.0
                ? NamedTextColor.RED
                : remainingSeconds <= 5.0 ? NamedTextColor.YELLOW : NamedTextColor.GRAY;

        Component title = Component.text("🎣 ", NamedTextColor.AQUA)
                .append(Component.text(String.format("%.1fm", distance), distanceColor))
                .append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                .append(Component.text(String.format("%.1fs", remainingSeconds), timeColor));

        if (currentCombo >= COMBO_THRESHOLD) {
            title = title.append(Component.text(" | ", NamedTextColor.DARK_GRAY))
                    .append(Component.text("🔥" + currentCombo + "x", NamedTextColor.GOLD)
                            .decorate(TextDecoration.BOLD));
        }

        return title;
    }

    private void handleClick(@NotNull Player player, @NotNull TaskContext context, double clickPosition) {
        if (currentZone.containsPerfect(clickPosition))
            this.onPerfect(player);
        else if (currentZone.containsTarget(clickPosition))
            this.onSuccess(player);
        else
            this.onMiss(player);

    }

    private void onPerfect(@NotNull Player player) {
        successCount++;
        currentCombo++;

        double pull = PULL_PERFECT;
        if (currentCombo >= COMBO_THRESHOLD)
            pull *= COMBO_MULTIPLIER;

        rushTask.pullCloser(player, pull);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + TIME_EXTEND_PERFECT);

        flashColor = BossBar.Color.YELLOW;
        flashTicksRemaining = 5;

        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);

        this.randomizeZone();
    }

    private void onSuccess(@NotNull Player player) {
        successCount++;
        currentCombo++;

        double pull = PULL_NORMAL;
        if (currentCombo >= COMBO_THRESHOLD)
            pull *= COMBO_MULTIPLIER;

        rushTask.pullCloser(player, pull);
        rushTask.setMaxDuration(rushTask.getMaxDuration() + TIME_EXTEND_NORMAL);

        flashColor = BossBar.Color.GREEN;
        flashTicksRemaining = 4;

        player.playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.2f);

        this.randomizeZone();
    }

    private void onMiss(@NotNull Player player) {
        currentCombo = 0;

        flashColor = BossBar.Color.RED;
        flashTicksRemaining = 5;

        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);

        this.randomizeZone();
    }

    private void randomizeSpeed() {
        final double difficultyBonus = successCount * SPEED_SCALING_PER_SUCCESS;
        final double baseSpeed = Math.min(CURSOR_BASE_SPEED + difficultyBonus, CURSOR_MAX_SPEED);
        final double variance = baseSpeed * 0.25;
        cursorSpeed = baseSpeed + ThreadLocalRandom.current().nextDouble(-variance, variance);
    }

    private void randomizeZone() {
        this.currentZone = ZoneState.randomize();
    }

    private void onFishCaught(@NotNull Player player) {
        fishCaught = true;

        player.showTitle(Title.title(
                Component.text("🎣 CAUGHT!", NamedTextColor.GOLD).decorate(TextDecoration.BOLD),
                Component.text("Excellent fishing!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(2), Duration.ofMillis(500))
        ));

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onReelIn(PlayerFishingReelInEvent event) {
        if (!event.getFishHookInstance().equals(fishHookInstance))
            return;

        capturedClickPosition.set(cursorPosition);
        event.setCancelled(true);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        INSTANCE.unregisterListener(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) return;

        if (progressBar != null) {
            player.hideBossBar(progressBar);
            progressBar = null;
        }

        if (sliderBar != null) {
            player.hideBossBar(sliderBar);
            sliderBar = null;
        }

        player.clearTitle();

        if (!fishCaught) {
            player.showTitle(Title.title(
                    Component.text("Fish Escaped!", NamedTextColor.RED),
                    Component.text("Better luck next time", NamedTextColor.GRAY),
                    Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(1), Duration.ofMillis(500))
            ));
            player.playSound(player.getLocation(), Sound.ENTITY_FISH_SWIM, 1.0f, 0.8f);
        }
    }

    private record ZoneState(
            double targetStart,
            double targetEnd,
            double perfectStart,
            double perfectEnd
    ) {
        private static final double ZONE_SIZE = (double) TARGET_ZONE_SEGMENTS / SLIDER_SEGMENTS;
        private static final double PERFECT_SIZE = (double) PERFECT_ZONE_SEGMENTS / SLIDER_SEGMENTS;

        static ZoneState randomize() {
            final double maxStart = 1.0 - ZONE_SIZE;
            final double targetStart = ThreadLocalRandom.current().nextDouble() * maxStart;
            final double targetEnd = targetStart + ZONE_SIZE;
            final double zoneCenter = targetStart + (ZONE_SIZE / 2.0);
            final double perfectStart = zoneCenter - (PERFECT_SIZE / 2.0);
            final double perfectEnd = zoneCenter + (PERFECT_SIZE / 2.0);
            return new ZoneState(targetStart, targetEnd, perfectStart, perfectEnd);
        }

        boolean containsTarget(double position) {
            return position >= targetStart && position <= targetEnd;
        }

        boolean containsPerfect(double position) {
            return position >= perfectStart && position <= perfectEnd;
        }
    }
}