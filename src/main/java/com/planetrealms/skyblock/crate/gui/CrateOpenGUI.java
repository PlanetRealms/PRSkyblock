package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.CrateOpeningService;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.crate.config.CrateSection;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Crate slotbot with five vertical positions per reel and a centered result.
 */
@NotNullByDefault
public class CrateOpenGUI extends ConfigChestGUI {
    private static final int REEL_COUNT = 5;
    private static final int REEL_HEIGHT = 5;

    private final CrateConfig crate;
    private final CrateGUIConfig guiConfig;
    private final Player viewer;
    private final StaticPane reelPane;
    private final StaticPane controlsPane;
    private final int[][] reelItems = new int[REEL_COUNT][REEL_HEIGHT];
    private final int[] outcomeIndices = new int[REEL_COUNT];
    private final int[] spinSteps = new int[REEL_COUNT];
    private final int[] nextSpinTicks = new int[REEL_COUNT];

    private int selectedCount = 1;
    private String selectedSection;
    private int animationTick;
    private int flashTick;
    private int flashTransitions;
    private boolean previewRunning;
    private boolean flashing;
    private boolean flashVisible = true;

    public CrateOpenGUI(CrateConfig crate, Player player) {
        super(crate.gui());

        if (!(this.config instanceof CrateGUIConfig config))
            throw new IllegalArgumentException("Crate GUI must use a CrateGUIConfig: " + crate.gui());

        this.crate = crate;
        this.guiConfig = config;
        this.viewer = player;
        this.selectedSection = crate.getDefaultSectionId();
        this.validateLayout();
        this.selectedCount = this.guiConfig.getSelections().keySet().stream()
                .min(Integer::compareTo).orElseThrow();
        this.resetReels();
        this.reelPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.controlsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.addResolver(Placeholder.parsed("crate", crate.displayName()));
        this.addShardResolvers(player);
        this.initialize();
    }

    private void validateLayout() {
        final List<Integer> columns = this.guiConfig.getReelColumns();
        final List<Integer> rows = this.guiConfig.getReelRows();
        if (columns.size() != REEL_COUNT || rows.size() != REEL_HEIGHT)
            throw new IllegalArgumentException("Crate GUI requires five reel columns and five reel rows");

        int previousColumn = -1;
        for (final int column : columns) {
            if (column <= previousColumn || column > 8)
                throw new IllegalArgumentException("Crate reel columns must increase left to right");
            previousColumn = column;
        }

        int previousRow = -1;
        for (final int row : rows) {
            if (row <= previousRow || row >= this.getRows() - 1)
                throw new IllegalArgumentException("Crate reel rows must increase top to bottom and leave the control row free");
            previousRow = row;
        }

        for (final int row : rows)
            for (final int column : columns)
                if (this.config.getPattern()[row].charAt(column) != '0')
                    throw new IllegalArgumentException("All crate reel positions must use empty pattern slots");

        final var selections = this.guiConfig.getSelections();
        final var animation = this.guiConfig.getAnimation();
        if (selections.isEmpty() || animation == null)
            throw new IllegalArgumentException("Crate GUI must configure selections and animation");

        for (final var entry : this.crate.sections().entrySet()) {
            final CrateGUIConfig.SelectionButtons buttons = this.guiConfig.getSections().get(entry.getKey());
            if (buttons == null || !this.config.getItems().containsKey(buttons.available())
                    || !this.config.getItems().containsKey(buttons.selected()))
                throw new IllegalArgumentException("Missing crate section buttons for " + entry.getKey());
        }

        for (final var entry : selections.entrySet()) {
            final int count = entry.getKey();
            final CrateGUIConfig.SelectionButtons buttons = entry.getValue();
            if (count < 1 || count > REEL_COUNT || count % 2 == 0 || buttons == null
                    || !this.config.getItems().containsKey(buttons.available())
                    || !this.config.getItems().containsKey(buttons.selected()))
                throw new IllegalArgumentException("Invalid crate reel selection: " + count);
        }
        if (this.guiConfig.getOpenButton() == null
                || !this.config.getItems().containsKey(this.guiConfig.getOpenButton()))
            throw new IllegalArgumentException("Crate GUI must define an existing openButton");
        if (animation.spinSteps() < REEL_HEIGHT / 2 + 1
                || animation.staggerTicks() < 0 || animation.flashDelayTicks() < 0
                || animation.flashIntervalTicks() < 1 || animation.flashTransitions() < 1)
            throw new IllegalArgumentException("Invalid crate reel animation timing");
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

    private CrateSection activeSection() {
        final CrateSection section = this.crate.getSection(this.selectedSection);
        if (section == null)
            throw new IllegalStateException("Unknown crate section " + this.selectedSection);
        return section;
    }

    private void selectSection(Player player, String id) {
        if (this.previewRunning || this.selectedSection.equals(id))
            return;

        this.selectedSection = id;
        this.resetReels();
        this.refreshShardTitle(player);
        this.drawControls();
        this.drawReels();
        this.update();
    }

    private void drawControls() {
        this.controlsPane.clear();
        final TagResolver[] resolvers = new TagResolver[0];

        this.guiConfig.getSelections().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    final int count = entry.getKey();
                    final CrateGUIConfig.SelectionButtons buttons = entry.getValue();
                    this.setButton(
                            this.controlsPane,
                            this.selectedCount == count
                                    ? buttons.selected()
                                    : buttons.available(),
                            resolvers,
                            _ -> this.selectCount(count)
                    );
                });
        this.guiConfig.getSections().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    final String sectionId = entry.getKey();
                    final CrateGUIConfig.SelectionButtons buttons = entry.getValue();
                    this.setButton(
                            this.controlsPane,
                            this.selectedSection.equals(sectionId)
                                    ? buttons.selected()
                                    : buttons.available(),
                            resolvers,
                            event -> {
                                if (event.getWhoClicked() instanceof Player player)
                                    this.selectSection(player, sectionId);
                            }
                    );
                });

        this.setButton(
                this.controlsPane,
                this.guiConfig.getOpenButton(),
                resolvers,
                event -> {
                    if (event.getWhoClicked() instanceof Player player)
                        this.startPreview(player);
                }
        );
    }

    private void drawReels() {
        this.reelPane.clear();

        final List<CrateReward> rewards = this.activeSection().rewards();
        final List<Integer> columns = this.guiConfig.getReelColumns();
        final List<Integer> rows = this.guiConfig.getReelRows();
        final int startColumn = (REEL_COUNT - this.selectedCount) / 2;

        for (int lane = 0; lane < this.selectedCount; lane++) {
            final int column = columns.get(startColumn + lane);
            for (int rowIndex = 0; rowIndex < REEL_HEIGHT; rowIndex++) {
                if (this.flashing && !this.flashVisible && rowIndex == REEL_HEIGHT / 2)
                    continue;

                final ItemStack item;
                if (rewards.isEmpty()) {
                    item = new ItemStack(Material.BARRIER);
                } else {
                    final CrateReward reward = rewards.get(this.reelItems[lane][rowIndex]);
                    item = reward.getPreviewItem().builder().build();
                }

                this.reelPane.addItem(
                        new GuiItem(item),
                        Slot.fromIndex(rows.get(rowIndex) * 9 + column)
                );
            }
        }
    }

    private void resetReels() {
        final List<CrateReward> rewards = this.activeSection().rewards();
        if (rewards.isEmpty())
            return;

        for (final int[] reel : this.reelItems)
            for (int row = 0; row < REEL_HEIGHT; row++)
                reel[row] = this.crate.rollOccurrenceIndex(rewards);
    }

    private void addShardResolvers(Player player) {
        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        final CrateSection active = this.activeSection();
        final int shards = prPlayer == null ? 0 : prPlayer.getCrateShards(this.crate.getSectionKey(this.selectedSection));
        this.addResolver(Placeholder.unparsed("section", active.displayName()));
        this.addResolver(Placeholder.unparsed("shards", String.valueOf(shards)));
        this.addResolver(Placeholder.unparsed("shards_required", String.valueOf(active.shardsRequired())));

        for (final var entry : this.crate.sections().entrySet()) {
            final String sectionId = entry.getKey();
            final CrateSection section = entry.getValue();
            final int sectionShards = prPlayer == null ? 0 : prPlayer.getCrateShards(this.crate.getSectionKey(sectionId));
            this.addResolver(Placeholder.unparsed("shards_" + sectionId, String.valueOf(sectionShards)));
            this.addResolver(Placeholder.unparsed("shards_required_" + sectionId, String.valueOf(section.shardsRequired())));
        }
    }

    @Override
    public void updateTitle() {
        super.updateTitle(PlaceholderAPI.setPlaceholders(this.viewer, this.config.getTitle()));
    }

    private void refreshShardTitle(Player player) {
        this.clearResolvers();
        this.addResolver(Placeholder.parsed("crate", this.crate.displayName()));
        this.addShardResolvers(player);
        this.updateTitle();
    }

    private void startPreview(Player player) {
        if (this.previewRunning)
            return;

        if (this.activeSection().rewards().isEmpty()) {
            player.sendMessage(ColorUtils.color("<red>This crate has no rewards configured."));
            return;
        }

        final CrateOpeningService.Opening opening = CrateOpeningService.open(
                player,
                this.crate,
                this.selectedSection,
                this.selectedCount
        );
        if (opening == null)
            return;

        this.previewRunning = true;
        this.flashing = false;
        this.flashVisible = true;
        this.flashTransitions = 0;
        this.flashTick = 0;
        this.animationTick = 0;
        Arrays.fill(this.spinSteps, 0);
        for (int lane = 0; lane < this.selectedCount; lane++) {
            this.nextSpinTicks[lane] = lane * this.guiConfig.getAnimation().staggerTicks();
            this.outcomeIndices[lane] = opening.rewardIndex(lane);
        }

        final var animationTask = Tasks.timer(
                INSTANCE,
                0L,
                1L,
                context -> {
                    if (!opening.isPending()) {
                        context.cancel();
                        this.resetAnimation();
                        return;
                    }

                    final boolean viewing = player.isOnline() && this.getViewerCount() > 0;
                    try {
                        if (this.advanceAnimation(player, viewing) && viewing) {
                            this.drawReels();
                            this.update();
                        }
                    } catch (RuntimeException exception) {
                        context.cancel();
                        this.resetAnimation();
                        opening.finish();
                        throw exception;
                    }

                    if (!this.previewRunning) {
                        context.cancel();
                        if (opening.finish() && player.isOnline()) {
                            player.sendMessage(ColorUtils.color(
                                    "<green>Crate opening finished. Your rewards have been granted."
                            ));
                        }
                    }
                }
        );
        try {
            INSTANCE.getTaskScheduler().schedule(animationTask);
        } catch (RuntimeException exception) {
            this.resetAnimation();
            opening.finish();
            throw exception;
        }

        INSTANCE.getCrateModelManager().refreshHolograms(player);
        this.refreshShardTitle(player);
    }

    private void resetAnimation() {
        this.previewRunning = false;
        this.flashing = false;
        this.flashVisible = true;
    }

    private boolean advanceAnimation(Player player, boolean viewing) {
        if (this.flashing) {
            if (this.flashTick < 0) {
                this.flashTick++;
                return false;
            }

            if (this.flashTick++ % this.guiConfig.getAnimation().flashIntervalTicks() != 0)
                return false;

            this.flashVisible = !this.flashVisible;
            if (++this.flashTransitions >= this.guiConfig.getAnimation().flashTransitions())
                this.resetAnimation();
            return true;
        }

        boolean changed = false;
        boolean finished = true;
        for (int lane = 0; lane < this.selectedCount; lane++) {
            if (this.spinSteps[lane] >= this.guiConfig.getAnimation().spinSteps())
                continue;

            if (this.animationTick < this.nextSpinTicks[lane]) {
                finished = false;
                continue;
            }

            final int step = ++this.spinSteps[lane];
            System.arraycopy(this.reelItems[lane], 0, this.reelItems[lane], 1, REEL_HEIGHT - 1);
            this.reelItems[lane][0] = step == this.guiConfig.getAnimation().spinSteps() - REEL_HEIGHT / 2
                    ? this.outcomeIndices[lane]
                    : this.crate.rollOccurrenceIndex(this.activeSection().rewards());
            if (viewing) {
                final float progress = (step - 1f) / Math.max(1, this.guiConfig.getAnimation().spinSteps() - 1);
                final float pitch = 1.6f - progress * 0.9f + lane * 0.03f;
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, pitch);
                if (step == this.guiConfig.getAnimation().spinSteps())
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.3f, 1.0f + lane * 0.08f);
            }

            this.nextSpinTicks[lane] = this.animationTick + 2 + step / 3;
            changed = true;
            if (step < this.guiConfig.getAnimation().spinSteps())
                finished = false;
        }
        this.animationTick++;

        if (finished) {
            this.flashing = true;
            this.flashTick = -this.guiConfig.getAnimation().flashDelayTicks();
        }

        return changed;
    }
}
