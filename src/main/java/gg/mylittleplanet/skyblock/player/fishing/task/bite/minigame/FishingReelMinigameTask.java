package gg.mylittleplanet.skyblock.player.fishing.task.bite.minigame;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishHookInstance;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingReelInEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteRushTask;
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

@Getter
public class FishingReelMinigameTask extends AbstractTask implements Listener {
    private final @NotNull JavaPlugin plugin;
    private final @NotNull FishingFloatHookTask floatHookTask;
    private final @NotNull FishHookInstance fishHookInstance;
    private final @NotNull FishingBiteRushTask rushTask;

    private final FishingMinigameSlider slider;
    private final FishingMinigameFeedback feedback;
    private final FishingComboTracker comboTracker;
    private final FishingMinigameBossBars bossBars;

    private final AtomicReference<Boolean> clickDetected = new AtomicReference<>(false);

    private boolean fishCaught = false;

    public FishingReelMinigameTask(@NotNull JavaPlugin plugin,
                                   @NotNull FishingFloatHookTask floatHookTask,
                                   @NotNull FishingBiteRushTask rushTask) {
        super(plugin);
        this.plugin = plugin;
        this.floatHookTask = floatHookTask;
        this.fishHookInstance = floatHookTask.getFishHookInstance();
        this.rushTask = rushTask;

        this.slider = new FishingMinigameSlider();
        this.feedback = new FishingMinigameFeedback();
        this.comboTracker = new FishingComboTracker();
        this.bossBars = new FishingMinigameBossBars(slider);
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
        comboTracker.reset();
        feedback.reset();
        slider.reset();

        final Player player = fishHookInstance.getOwner().getOnlinePlayer();
        if (player == null) {
            context.cancel();
            return;
        }

        bossBars.showAll(player);
        // Progress bar will be updated in execute
    }

    @Override
    public void execute(@NotNull TaskContext context) {
        final MLPPlayer mlpPlayer = fishHookInstance.getOwner();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) {
            context.cancel();
            return;
        }

        feedback.tick();
        slider.tick(feedback, comboTracker.getSuccessCount());

        if (clickDetected.getAndSet(false)) {
            final FishingHitResult result = slider.checkHit();
            comboTracker.recordHit(result);
            if (result.isSuccessful()) {
                rushTask.pullCloser(player, comboTracker.calculatePull(result));
                rushTask.setMaxDuration(rushTask.getMaxDuration() + result.getTimeExtension());
            }
            feedback.trigger(result);
            feedback.playHitSound(player, result);
            slider.randomizeZone();
        }

        double distance = rushTask.getDistanceToPlayer(player);
        double remainingSeconds = rushTask.getRemainingTicks() / 20.0;
        bossBars.updateProgressBar(
                rushTask.getRemainingTicks(),
                rushTask.getMaxDuration(),
                bossBars.buildProgressBarTitle(
                        distance,
                        remainingSeconds,
                        comboTracker.isComboActive(),
                        comboTracker.getCurrentCombo()
                )
        );

        if (distance <= 2.5) {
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
            }
        }
        bossBars.reset();
    }
}