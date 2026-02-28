package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.logic.FishMovement;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public class FishingReelMinigameTask extends AbstractTask implements Listener {
    // Tuning knobs (adjust to taste)
    private static final double START_PROGRESS_MIN = 0.20;
    private static final double START_PROGRESS_MAX = 0.30;

    private static final double PROGRESS_GAIN_PERFECT = 0.18;
    private static final double PROGRESS_GAIN_NORMAL  = 0.10;
    private static final double PROGRESS_LOSS_MISS    = 0.14;

    // passive drain when no click happens (per tick)
    private static final double PROGRESS_DRAIN_PER_TICK = 0.003;

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;

    // Fish movement (replaces rushTask)
    private final @NotNull FishMovement fishMovement;

    private final FishingMinigameSlider slider;
    private final FishingMinigameFeedback feedback;
    private final FishingComboTracker comboTracker;
    private final FishingMinigameBossBars bossBars;
    

    private final AtomicBoolean clickDetected = new AtomicBoolean(false);
    private boolean fishCaught = false;

    private long maxDuration = 200L;
    private int successfulReels = 0;
    private double catchProgress;

    public FishingReelMinigameTask(@NotNull JavaPlugin plugin,
                                   @NotNull FishingFloatHookTask floatHookTask) {
        super(plugin);
        this.plugin = plugin;
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();

        // Create the fish movement handler
        this.fishMovement = new FishMovement(
                floatHookTask.getCarrier(),
                floatHookTask::getLiquidType
        );

        this.slider = new FishingMinigameSlider();
        this.feedback = new FishingMinigameFeedback();
        this.comboTracker = new FishingComboTracker();
        this.bossBars = new FishingMinigameBossBars(slider);
        this.catchProgress = ThreadLocalRandom.current().nextDouble(START_PROGRESS_MIN, START_PROGRESS_MAX);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(ctx -> fishHookInstance.isValid() && (ctx.getExecutionCount() < maxDuration))
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        Bukkit.getPluginManager().registerEvents(this, plugin);

        // Reset all state
        comboTracker.reset();
        feedback.reset();
        slider.reset();
        fishMovement.reset();

        // Unfreeze the float so it can move
        floatHookTask.setFrozen(false);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        bossBars.showAll(player);
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        final MLPPlayer mlpPlayer = fishHookInstance.getOwner();
        final Player player = mlpPlayer.getOnlinePlayer();

        if (player == null) {
            context.cancel();
            return;
        }

        // === Tick fish movement ===
        fishMovement.tick(player);

        // === Tick minigame components ===
        feedback.tick();
        slider.tick(feedback, comboTracker.getSuccessCount());

        // === Handle player input ===
        // Passive drain if the player waits too long (always drains a bit)
        catchProgress = Math.max(0.0, catchProgress - PROGRESS_DRAIN_PER_TICK);

        if (clickDetected.getAndSet(false)) {
            final FishingHitResult result = slider.checkHit();
            comboTracker.recordHit(result);

            if (result.isSuccessful()) {
                fishMovement.pullCloser(player, comboTracker.calculatePull(result));
                successfulReels++;

                // Progress gain
                if (result == FishingHitResult.PERFECT) catchProgress += PROGRESS_GAIN_PERFECT;
                else catchProgress += PROGRESS_GAIN_NORMAL;
            } else {
                // Miss penalty
                catchProgress -= PROGRESS_LOSS_MISS;
            }

            // Clamp to [0..1]
            catchProgress = Math.min(Math.max(catchProgress, 0.0), 1.0);

            // Keep your existing time extension behavior if you still want it
            maxDuration += result.getTimeExtension();

            feedback.trigger(result);
            feedback.playHitSound(player, result);
            slider.randomizeZone();
        }

        // === Update UI ===
        double elapsedSeconds = context.getExecutionCount() / 20.0;

        bossBars.updateProgressBar(
                catchProgress,
                floatHookTask.getLiquidType(),
                bossBars.buildProgressBarTitle(
                        floatHookTask.getLiquidType(),
                        elapsedSeconds,
                        comboTracker.isComboActive(),
                        comboTracker.getCurrentCombo()
                )
        );

        if (catchProgress >= 1.0) {
            context.cancel();
            this.onFishCaught(player);
            return;
        }

        if (catchProgress <= 0.0) {
            context.cancel(); // onComplete will show "Fish Escaped!"
            return;
        }
    }

    private void onFishCaught(@NotNull Player player) {
        fishCaught = true;

        player.showTitle(Title.title(
                Component.text("🎣 CAUGHT!", NamedTextColor.GOLD).decorate(TextDecoration.BOLD),
                Component.text("Excellent fishing!", NamedTextColor.YELLOW),
                Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(2), Duration.ofMillis(500))
        ));

        feedback.playCatchSound(player);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    public void onReelIn(PlayerFishingReelInEvent event) {
        if (!event.getFishHookInstance().equals(fishHookInstance)) return;
        clickDetected.set(true);
        event.setCancelled(true);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        HandlerList.unregisterAll(this);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();

        if (player != null) {
            bossBars.hideAll(player);
            player.clearTitle();

            if (!fishCaught) {
                player.showTitle(Title.title(
                        Component.text("Fish Escaped!", NamedTextColor.RED),
                        Component.text("Better luck next time", NamedTextColor.GRAY),
                        Title.Times.times(Duration.ofMillis(100), Duration.ofSeconds(1), Duration.ofMillis(500))
                ));
                feedback.playEscapeSound(player);
            }
        }

        fishHookInstance.killHook();
        INSTANCE.getFishHookInstanceManager().remove(fishHookInstance.getFishHook().getUniqueId());
    }
}