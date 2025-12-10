package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Consumer;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
        this.patternPane = new PatternPane(0, 0, 9, this.getRows(), Pane.Priority.LOW, new Pattern(config.getPattern()));
        final String[] maskArray = new String[this.getRows()];

        for (int i = 0; i < this.getRows(); i++) {
            final StringBuilder builder = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                builder.append(config.getPattern()[i].charAt(j) != '0' ? "0" : "1");
            }

            maskArray[i] = builder.toString();
        }

        this.mask = new Mask(maskArray);
        this.overridePane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.MONITOR);

        this.addPane(this.patternPane);
    }

    public ConfigChestGUI(@NotNull String configName) {
        this(INSTANCE.getGUIConfigManager().getOrThrow(configName));
    }

    /**
     * Add a tag resolver for this inventory.
     * This will be added for all menu items and inventory title.
     * @param resolver Resolver to add
     */
    public void addResolver(@NotNull TagResolver resolver) {
        this.resolvers.add(resolver);
    }

    /**
     * Clear the list of tag resolvers.
     */
    public void clearResolvers() {
        this.resolvers.clear();
    }

    /**
     * Return a set of currently stored resolvers.
     * @return Currently stored resolvers.
     */
    public @NotNull Set<@NotNull TagResolver> getResolvers() {
        return this.resolvers;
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
                    if (enabledCount == logicalIndex) {
                        return y * width + x; // Return the actual slot index
                    }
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
                if (mask.isEnabled(x, y)) {
                    count++;
                }
            }
        }
        return count;
    }

    protected void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        this.updateTitle();

        final TagResolver[] array = this.resolvers.toArray(new TagResolver[0]);
        this.items.replaceAll((key, value) -> {
            final ConfigItemBuilder builder = value.itemBuilder().clone();
            return new GUIConfig.GUIButton(value.slot(), builder.addTagResolvers(array));
        });

        this.config.getButtonMappings().forEach((key, value) ->
                this.patternPane.bindItem(
                        key,
                        new GuiItem(value.build())
                )
        );


        this.addPane(this.overridePane);

        this.fill();
    }

    /**
     * Fill the inventory with custom items.
     * @implNote This may be called multiple times, if the inventory is updated.
     */
    protected abstract void fill();

    /**
     * Update the inventory's default items.
     */
    public void updateDefaults() {
        this.fill();
        this.update();
    }

    /**
     * Update the inventory's title.
     */
    public void updateTitle() {
        final TagResolver[] array = this.resolvers.toArray(new TagResolver[0]);
        this.setTitle(ComponentHolder.of(ColorUtils.color(this.config.getTitle(), array)));
    }

    /**
     * Set a button using a static pane.
     * @param pane Static pane to use
     * @param buttonName Name of the button in config
     * @param tagResolvers Tag resolvers to use
     * @param consumer Click callback
     */
    protected void setButton(@NotNull StaticPane pane,
                             @NotNull String buttonName,
                             @NotNull TagResolver[] tagResolvers,
                             @NotNull Consumer<@NotNull InventoryClickEvent> consumer) {
        final GUIConfig.GUIButton button = this.items.get(buttonName);
        pane.addItem(new GuiItem(button.itemBuilder().clone()
                        .addTagResolvers(tagResolvers)
                        .builder()
                        .hideFlags()
                        .build(),
                        consumer
                ),
                Slot.fromIndex(button.slot())
        );
    }

    /**
     * Make an item appear for a specific amount of ticks over others.
     * @param buttonName Name of the button in config
     * @param tagResolvers Tag resolvers to use
     * @param index Where to put this item
     * @param time Amount of ticks before it disappears
     */
    protected void popupItem(@NotNull String buttonName,
                             @NotNull TagResolver[] tagResolvers,
                             @NotNull Slot index,
                             int time) {
        final GUIConfig.GUIButton button = this.items.get(buttonName);
        this.overridePane.addItem(new GuiItem(button.itemBuilder().clone()
                        .addTagResolvers(tagResolvers)
                        .builder()
                        .hideFlags()
                        .build()
                ),
                index
        );
        this.update();

        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, time, ctx -> {
            this.overridePane.removeItem(index);
            this.update();
        }));
    }

    /**
     * Draw basic page buttons. They use previous_page and next_page in the config.
     * @param paginatedPane Paginated pane to use
     * @param staticPane Static pane to place the buttons
     */
    protected void drawPageButtons(@NotNull PaginatedPane paginatedPane,
                                   @NotNull StaticPane staticPane) {
        final GUIConfig.GUIButton previousPage = this.items.get("previous_page");
        final Slot previousPageSlot = Slot.fromIndex(previousPage.slot());
        if (paginatedPane.getPage() > 0)
            staticPane.addItem(new GuiItem(previousPage.itemBuilder().build(), event -> {
                paginatedPane.setPage(paginatedPane.getPage() - 1);
                this.drawPageButtons(paginatedPane, staticPane);
                this.update();
            }), previousPageSlot);
        else
            staticPane.removeItem(previousPageSlot);

        final GUIConfig.GUIButton nextPage = this.items.get("next_page");
        final Slot nextPageSlot = Slot.fromIndex(nextPage.slot());
        if (paginatedPane.getPage() < (paginatedPane.getPages() - 1))
            staticPane.addItem(new GuiItem(nextPage.itemBuilder().build(), event -> {
                paginatedPane.setPage(paginatedPane.getPage() + 1);
                this.drawPageButtons(paginatedPane, staticPane);
                this.update();
            }), nextPageSlot);
        else
            staticPane.removeItem(nextPageSlot);
    }

}
