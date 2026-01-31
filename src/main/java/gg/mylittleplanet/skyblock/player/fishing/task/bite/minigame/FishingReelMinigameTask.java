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
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME gets stuck when it hits the padded boundary once. Then it doesn't recover.
// FIXME if player stands too far from the lake, the fish gets stuck too far away and can never be caught.
// FIXME fish should should move at least a bit when it's on the padded boundary.
// FIXME fish movement needs to be optimized and properly commented + cleaned up
// FIXME reset should not be necessary to have in events. It can technically stay in the movement, but not sure if it's even needed?
@Getter
public class FishingReelMinigameTask extends AbstractTask implements Listener {
    // Add constant at top of class
    private static final int MINIMUM_REELS_TO_CATCH = 1;
    private static final double CATCH_DISTANCE = 2.5;

    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;

    // Fish movement (replaces rushTask)
    private final @NotNull FishMovement fishMovement;

    private final FishingMinigameSlider slider;
    private final FishingMinigameFeedback feedback;
    private final FishingComboTracker comboTracker;
    private final FishingMinigameBossBars bossBars;

    private final AtomicReference<Boolean> clickDetected = new AtomicReference<>(false);
    private boolean fishCaught = false;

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
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(() -> fishHookInstance.isValid() && fishMovement.isActive())
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        INSTANCE.registerListener(this);

        // Reset all state
        comboTracker.reset();
        feedback.reset();
        slider.reset();
        fishMovement.reset();

        // Unfreeze the float so it can move
        floatHookTask.setFrozen(false);

        // Set initial duration (can be adjusted based on fish difficulty)
        fishMovement.setMaxDuration(200L);

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) {
            context.cancel();
            return;
        }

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
        boolean movementActive = fishMovement.tick(player);

        if (!movementActive) {
            // Duration exceeded - fish escapes
            context.cancel();
            return;
        }

        // === Tick minigame components ===
        feedback.tick();
        slider.tick(feedback, comboTracker.getSuccessCount());

        // === Handle player input ===
        if (clickDetected.getAndSet(false)) {
            final FishingHitResult result = slider.checkHit();
            comboTracker.recordHit(result);

            if (result.isSuccessful())
                fishMovement.pullCloser(player, comboTracker.calculatePull(result));

            // Always apply time change (positive or negative)
            fishMovement.setMaxDuration(fishMovement.getMaxDuration() + result.getTimeExtension());

            feedback.trigger(result);
            feedback.playHitSound(player, result);
            slider.randomizeZone();
        }

        // === Update UI ===
        double distance = fishMovement.getDistanceToPlayer(player);
        double remainingSeconds = fishMovement.getRemainingTicks() / 20.0;

        bossBars.updateProgressBar(
                fishMovement.getRemainingTicks(),
                fishMovement.getMaxDuration(),
                bossBars.buildProgressBarTitle(
                        distance,
                        remainingSeconds,
                        comboTracker.isComboActive(),
                        comboTracker.getCurrentCombo()
                )
        );

        if (distance <= CATCH_DISTANCE && fishMovement.hasMinimumReels(MINIMUM_REELS_TO_CATCH)) {
            context.cancel();
            this.onFishCaught(player);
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
        INSTANCE.unregisterListener(this);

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
                fishHookInstance.killHook();
            }
        }

        bossBars.reset();
    }
}