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

import java.util.HashSet;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * A visual-only crate slotbot. Selecting or previewing reels never consumes
 * items, rolls rewards, or grants anything.
 */
public class CrateOpenGUI extends ConfigChestGUI {
    private final @NotNull CrateConfig crate;
    private final @NotNull CrateGUIConfig guiConfig;
    private final StaticPane reelPane;
    private final StaticPane controlsPane;

    private int selectedCount = 1;
    private int previewStep;
    private boolean previewRunning;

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
        final List<Integer> columns = this.guiConfig.getReelColumns();
        final List<Integer> rows = this.guiConfig.getReelRows();
        if (columns == null || rows == null
                || columns.size() != 5 || rows.size() != 3
                || new HashSet<>(columns).size() != 5
                || new HashSet<>(rows).size() != 3
                || columns.stream().anyMatch(column -> column < 0 || column > 8)
                || rows.stream().anyMatch(row -> row < 0 || row >= this.getRows()))
            throw new IllegalArgumentException("Crate GUI requires five distinct columns and three distinct rows");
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

        final List<CrateReward> rewards = this.crate.rewards();
        final List<Integer> columns = this.guiConfig.getReelColumns();
        final List<Integer> rows = this.guiConfig.getReelRows();
        final int startColumn = (columns.size() - this.selectedCount) / 2;

        for (int lane = 0; lane < this.selectedCount; lane++) {
            final int column = columns.get(startColumn + lane);
            for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
                final ItemStack item;
                if (rewards.isEmpty()) {
                    item = new ItemStack(Material.BARRIER);
                } else {
                    final int rewardIndex = Math.floorMod(this.previewStep + lane * 2 + rowIndex, rewards.size());
                    item = rewards.get(rewardIndex).getPreviewItem().builder().build();
                }

                this.reelPane.addItem(new GuiItem(item),
                        Slot.fromIndex(rows.get(rowIndex) * 9 + column));
            }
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
        this.previewStep = 0;
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 0L, 3L, context -> {
            if (this.getViewerCount() == 0) {
                this.previewRunning = false;
                context.cancel();
                return;
            }

            if (++this.previewStep >= 24) {
                this.previewStep = 0;
                this.previewRunning = false;
                context.cancel();
                player.sendMessage(ColorUtils.color("<yellow>Crate preview finished. No rewards were granted."));
            }

            this.drawReels();
            this.update();
        }));
    }
}
