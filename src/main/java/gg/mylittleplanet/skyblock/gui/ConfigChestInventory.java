package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public abstract class ConfigChestInventory extends ChestGui {

    protected final @NotNull InventoryConfig config;
    protected final @NotNull PatternPane patternPane;
    protected final @NotNull Mask mask;

    private boolean initialized;

    public ConfigChestInventory(@NotNull InventoryConfig config, @NotNull TagResolver... resolvers) {
        super(config.pattern().length, ComponentHolder.of(ColorUtils.color(config.title(), resolvers)));
        this.config = config;
        this.patternPane = new PatternPane(0, 0, 9, this.getRows(), Pane.Priority.LOW, new Pattern(config.pattern()));
        final String[] maskArray = new String[this.getRows()];

        for (int i = 0; i < this.getRows(); i++) {
            final StringBuilder builder = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                builder.append(config.pattern()[i].charAt(j) != '0' ? "0" : "1");
            }

            maskArray[i] = builder.toString();
        }

        this.mask = new Mask(maskArray);

        this.addPane(this.patternPane);
    }

    public ConfigChestInventory(@NotNull String configName) {
        this(MLPSkyblock.INSTANCE.getInventoryConfigManager().getOrThrow(configName));
    }

    public ConfigChestInventory(@NotNull String configName, @NotNull TagResolver... resolver) {
        this(MLPSkyblock.INSTANCE.getInventoryConfigManager().getOrThrow(configName), resolver);
    }

    protected void initialize() {
        if (this.initialized) return;

        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.config.buttonMappings().forEach((key, value) ->
                this.patternPane.bindItem(
                        key,
                        new GuiItem(value.build())
                )
        );

        this.fill();
        this.scheduleTasks();

        this.initialized = true;
    }

    protected abstract void fill();
    protected void scheduleTasks() {
        // Designed to be overridden.
    }

    // FIXME guis are not initialized async this way
    @Override
    public void show(@NotNull HumanEntity humanEntity) {
        this.initialize();

        super.show(humanEntity);
    }

    public void updateDefaults() {
        this.fill();
    }

    protected void setButton(@NotNull StaticPane pane,
                             @NotNull String buttonName,
                             @NotNull TagResolver[] tagResolvers,
                             @NotNull Consumer<@NotNull InventoryClickEvent> consumer) {
        final InventoryConfig.InventoryItem button = this.config.items().get(buttonName);
        pane.addItem(new GuiItem(button.itemBuilder().clone()
                        .setTagResolvers(tagResolvers)
                        .builder()
                        .hideFlags()
                        .build(),
                        consumer
                ),
                Slot.fromIndex(button.slot())
        );
    }
}
