package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Visual-only horizontal crate slotbot. A preview never consumes or awards items.
 */
public class CrateOpenGUI extends ConfigChestGUI {
    private static final int REEL_COUNT = 5;
    private static final int SPIN_STEPS = 19;
    private static final int START_STAGGER_TICKS = 10;
    private static final int FLASH_INTERVAL_TICKS = 4;
    private static final int FLASH_TRANSITIONS = 6;

    private final @NotNull CrateConfig crate;
    private final @NotNull CrateGUIConfig guiConfig;
    private final StaticPane reelPane;
    private final StaticPane controlsPane;
    private final int[] rewardIndices = {0, 1, 2, 3, 4};
    private final int[] spinSteps = new int[REEL_COUNT];
    private final int[] nextSpinTicks = new int[REEL_COUNT];

    private int selectedCount = 1;
    private int animationTick;
    private int flashTransitions;
    private boolean previewRunning;
    private boolean flashing;
    private boolean flashVisible = true;

    public CrateOpenGUI(@NotNull CrateConfig crate) {
        super(crate.gui());

        if (!(this.config instanceof CrateGUIConfig config))
            throw new IllegalArgumentException("Crate GUI must use a CrateGUIConfig: " + crate.gui());

        this.crate = crate;
        this.guiConfig = config;
        this.validateLayout();
        this.reelPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.controlsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.addResolver(Placeholder.parsed("crate", crate.displayName()));
        this.initialize();
    }

    private void validateLayout() {
        final List<Integer> slots = this.guiConfig.getReelSlots();
        if (slots == null || slots.size() != REEL_COUNT)
            throw new IllegalArgumentException("Crate GUI requires five reel slots");

        int previousSlot = -1;
        for (final int slot : slots) {
            if (slot < 0 || slot >= this.getRows() * 9
                    || slot <= previousSlot
                    || (previousSlot >= 0 && slot / 9 != previousSlot / 9)
                    || this.config.getPattern()[slot / 9].charAt(slot % 9) != '0')
                throw new IllegalArgumentException("Crate reel slots must form one left-to-right row on empty pattern slots");
            previousSlot = slot;
        }
    }

    @Override
    protected void fill() {
        this.drawControls();
        this.drawReels();

        this.addPane(Slot.fromIndex(0), this.reelPane);
        this.addPane(Slot.fromIndex(0), this.controlsPane);
    }

    private void selectCount(int count) {
        if (this.previewRunning) return;

        this.selectedCount = count;
        this.drawControls();
        this.drawReels();
        this.update();
    }

    private void drawControls() {
        this.controlsPane.clear();
        final TagResolver[] resolvers = new TagResolver[0];

        this.setButton(this.controlsPane, this.selectedCount == 1 ? "selected_one" : "one",
                resolvers, _ -> this.selectCount(1));
        this.setButton(this.controlsPane, this.selectedCount == 3 ? "selected_three" : "three",
                resolvers, _ -> this.selectCount(3));
        this.setButton(this.controlsPane, this.selectedCount == 5 ? "selected_five" : "five",
                resolvers, _ -> this.selectCount(5));
        this.setButton(this.controlsPane, "preview", resolvers, event -> {
            if (event.getWhoClicked() instanceof Player player)
                this.startPreview(player);
        });
    }

    private void drawReels() {
        this.reelPane.clear();

        if (this.flashing && !this.flashVisible)
            return;

        final List<CrateReward> rewards = this.crate.rewards();
        final List<Integer> slots = this.guiConfig.getReelSlots();
        final int startSlot = (REEL_COUNT - this.selectedCount) / 2;

        for (int lane = 0; lane < this.selectedCount; lane++) {
            final ItemStack item = rewards.isEmpty()
                    ? new ItemStack(Material.BARRIER)
                    : rewards.get(Math.floorMod(this.rewardIndices[lane], rewards.size()))
                            .getPreviewItem().builder().build();

            this.reelPane.addItem(new GuiItem(item),
                    Slot.fromIndex(slots.get(startSlot + lane)));
        }
    }

    private void startPreview(@NotNull Player player) {
        if (this.previewRunning)
            return;

        if (this.crate.rewards().isEmpty()) {
            player.sendMessage(ColorUtils.color("<red>This crate has no rewards configured."));
            return;
        }

        this.previewRunning = true;
        this.flashing = false;
        this.flashVisible = true;
        this.flashTransitions = 0;
        this.animationTick = 0;
        Arrays.fill(this.spinSteps, 0);
        for (int lane = 0; lane < this.selectedCount; lane++)
            this.nextSpinTicks[lane] = lane * START_STAGGER_TICKS;

        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 0L, 1L, context -> {
            if (this.getViewerCount() == 0 || !player.isOnline()) {
                this.previewRunning = false;
                this.flashing = false;
                this.flashVisible = true;
                context.cancel();
                return;
            }

            if (this.advanceAnimation(player)) {
                this.drawReels();
                this.update();
            }

            if (!this.previewRunning) {
                context.cancel();
                player.sendMessage(ColorUtils.color("<yellow>Crate preview finished. No rewards were granted."));
            }
        }));
    }

    private boolean advanceAnimation(@NotNull Player player) {
        if (this.flashing) {
            if (this.animationTick++ % FLASH_INTERVAL_TICKS != 0)
                return false;

            this.flashVisible = !this.flashVisible;
            if (++this.flashTransitions >= FLASH_TRANSITIONS) {
                this.flashing = false;
                this.previewRunning = false;
                this.flashVisible = true;
            }
            return true;
        }

        boolean changed = false;
        boolean finished = true;
        for (int lane = 0; lane < this.selectedCount; lane++) {
            if (this.spinSteps[lane] >= SPIN_STEPS)
                continue;

            if (this.animationTick < this.nextSpinTicks[lane]) {
                finished = false;
                continue;
            }

            this.rewardIndices[lane] = (this.rewardIndices[lane] + 1) % this.crate.rewards().size();
            this.guiConfig.getReelTickSound().play(player);
            final int step = ++this.spinSteps[lane];
            this.nextSpinTicks[lane] = this.animationTick + 2 + step / 3;
            changed = true;
            if (step < SPIN_STEPS)
                finished = false;
        }
        this.animationTick++;

        if (finished) {
            this.flashing = true;
            this.animationTick = 0;
        }

        return changed;
    }
}
