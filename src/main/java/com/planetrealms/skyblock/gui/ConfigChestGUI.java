package com.planetrealms.skyblock.gui;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.PaginatedPane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.PatternPane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Mask;
import com.planetrealms.IF.pane.util.Pattern;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public abstract class ConfigChestGUI extends ChestGui {
    protected final @NotNull GUIConfig config;
    protected final @NotNull PatternPane patternPane;
    protected final @NotNull Mask mask;
    protected final @NotNull Map<@NotNull String, GUIConfig.@NotNull GUIButton> items;
    private final @NotNull StaticPane overridePane;
    private final @NotNull Set<@NotNull TagResolver> resolvers = new HashSet<>();

    public ConfigChestGUI(@NotNull GUIConfig config) {
        super(config.getPattern().length, ComponentHolder.of(ColorUtils.color(config.getTitle()))); // no placeholders parsed yet
        this.config = config;
        this.items = new HashMap<>(config.getItems());
        this.patternPane = new PatternPane(9, this.getRows(), Pane.Priority.LOW, new Pattern(config.getPattern()));
        final String[] maskArray = new String[this.getRows()];

        for (int i = 0; i < this.getRows(); i++) {
            final StringBuilder builder = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                builder.append(config.getPattern()[i].charAt(j) != '0' ? "0" : "1");
            }

            maskArray[i] = builder.toString();
        }

        this.mask = new Mask(maskArray);
        this.overridePane = new StaticPane(9, this.getRows(), Pane.Priority.MONITOR);

        this.addPane(Slot.fromIndex(0), this.patternPane);
    }

    public ConfigChestGUI(@NotNull String configName) {
        this(INSTANCE.getGUIConfigManager().getOrThrow(configName));
    }

    public void addResolver(@NotNull TagResolver resolver) {
        this.resolvers.add(resolver);
    }

    public void clearResolvers() {
        this.resolvers.clear();
    }

    public @NotNull Set<@NotNull TagResolver> getResolvers() {
        return this.resolvers;
    }

    protected @NotNull Map<@NotNull String, @NotNull String> getActionPlaceholders() {
        return Map.of();
    }

    /**
     * Converts a logical slot index to the actual physical slot index based on enabled mask positions.
     * For example, if mask has enabled slots at [1, 3, 5, 8], then:
     * - logicalIndex 0 returns actual slot 1
     * - logicalIndex 1 returns actual slot 3
     * - logicalIndex 2 returns actual slot 5, etc.
     *
     * @param mask         The mask to check for enabled positions
     * @param logicalIndex The logical slot index (0-based, counting only enabled slots)
     * @return The actual physical slot index, or -1 if logicalIndex is out of bounds
     */
    protected int getActualSlotFromLogicalIndex(@NotNull Mask mask, int logicalIndex) {
        final int width = mask.getLength();
        final int height = mask.getHeight();
        int enabledCount = 0;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (mask.isEnabled(x, y)) {
                    if (enabledCount == logicalIndex)
                        return y * width + x; // Return the actual slot index
                    enabledCount++;
                }
            }
        }

        return -1; // logicalIndex is out of bounds
    }

    /**
     * Counts the number of enabled slots in the given mask.
     *
     * @param mask The mask to count enabled slots in
     * @return The number of enabled slots
     */
    protected int getEnabledSlotCount(Mask mask) {
        int count = 0;
        for (int y = 0; y < mask.getHeight(); y++) {
            for (int x = 0; x < mask.getLength(); x++) {
                if (mask.isEnabled(x, y))
                    count++;
            }
        }
        return count;
    }

    protected void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        this.updateTitle();

        final TagResolver[] array = this.resolvers.toArray(TagResolver[]::new);
        this.items.replaceAll((_, value) -> {
            final ConfigItemBuilder builder = value.itemBuilder().clone();
            return new GUIConfig.GUIButton(value.slots(), builder.addTagResolvers(array));
        });

        this.config.getButtonMappings().forEach((key, mapping) ->
                this.patternPane.bindItem(
                        key,
                        GuiButton.of(mapping.itemBuilder().clone().addTagResolvers(array).builder(), event -> {
                            event.setCancelled(true);
                            if (mapping.actions().isEmpty() || !(event.getWhoClicked() instanceof Player player))
                                return;

                            final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
                            if (prPlayer == null) return;

                            INSTANCE.getCustomActionManager().runActionAsync(
                                    new PlayerActionContext(prPlayer),
                                    mapping.actions(),
                                    this.getActionPlaceholders(),
                                    false
                            );
                        })
                )
        );


        this.addPane(Slot.fromIndex(0), this.overridePane);

        this.fill();
    }

    protected abstract void fill();

    public void updateDefaults() {
        this.fill();
        this.update();
    }

    public void updateTitle() {
        this.updateTitle(this.config.getTitle());
    }

    protected void updateTitle(@NotNull String title) {
        final TagResolver[] array = this.resolvers.toArray(TagResolver[]::new);
        this.setTitle(ComponentHolder.of(ColorUtils.color(title, array)));
    }

    protected void setButton(@NotNull StaticPane pane,
                             @NotNull String buttonName,
                             @NotNull TagResolver[] tagResolvers,
                             @NotNull Consumer<@NotNull InventoryClickEvent> consumer) {
        final GUIConfig.GUIButton button = this.items.get(buttonName);

        for (int slot : button.slots()) {
            pane.addItem(GuiButton.of(button.itemBuilder().clone()
                                    .addTagResolvers(tagResolvers)
                                    .builder()
                                    .hideFlags(),
                            consumer
                    ),
                    Slot.fromIndex(slot)
            );
        }
    }

    protected void popupItem(@NotNull String buttonName,
                             @NotNull TagResolver[] tagResolvers,
                             @NotNull Slot index,
                             int time) {
        final GUIConfig.GUIButton button = this.items.get(buttonName);
        this.overridePane.addItem(GuiButton.of(button.itemBuilder().clone()
                        .addTagResolvers(tagResolvers)
                        .builder()
                        .hideFlags()
                ),
                index
        );
        this.update();

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, time, _ -> {
            this.overridePane.removeItem(index);
            this.update();
        }));
    }

    protected void drawPageButtons(@NotNull PaginatedPane paginatedPane,
                                   @NotNull StaticPane staticPane) {
        final GUIConfig.GUIButton previousPage = this.items.get("previous_page");

        for (int slotIndex : previousPage.slots()) {
            Slot slot = Slot.fromIndex(slotIndex);
            if (paginatedPane.getPage() > 0)
                staticPane.addItem(GuiButton.of(previousPage.itemBuilder().builder(), _ -> {
                    paginatedPane.setPage(paginatedPane.getPage() - 1);
                    this.drawPageButtons(paginatedPane, staticPane);
                    this.update();
                }), slot);
            else
                staticPane.removeItem(slot);
        }

        final GUIConfig.GUIButton nextPage = this.items.get("next_page");
        for (int slotIndex : nextPage.slots()) {
            Slot slot = Slot.fromIndex(slotIndex);
            if (paginatedPane.getPage() < (paginatedPane.getPages() - 1))
                staticPane.addItem(GuiButton.of(nextPage.itemBuilder().builder(), _ -> {
                    paginatedPane.setPage(paginatedPane.getPage() + 1);
                    this.drawPageButtons(paginatedPane, staticPane);
                    this.update();
                }), slot);
            else
                staticPane.removeItem(slot);
        }
    }

}
