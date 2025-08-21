package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;

public abstract class CustomChestInventory extends ChestGui {

    protected final @NotNull InventoryConfig config;
    protected final @NotNull PatternPane patternPane;
    protected final @NotNull Mask mask;
    public CustomChestInventory(@NotNull InventoryConfig config, @NotNull TagResolver... resolvers) {
        super(config.pattern().length, ComponentHolder.of(ColorUtils.color(config.title(), resolvers)));
        this.config = config;
        this.patternPane = new PatternPane(0, 0, 9, this.getRows(), Pane.Priority.LOW, new Pattern(config.pattern()));
        String[] maskArray = new String[this.getRows()];

        System.out.println(Arrays.toString(config.pattern()));

        for (int i = 0; i < this.getRows(); i++) {
            StringBuilder builder = new StringBuilder();
            for (int j = 0; j < 9; j++) {
                builder.append(config.pattern()[i].charAt(j) != '0' ? "0" : "1");
            }

            maskArray[i] = builder.toString();
        }

        for (int i = 0; i < maskArray.length; i++) {
            System.out.println(Arrays.toString(maskArray));
        }

        this.mask = new Mask(maskArray);
    }

    public CustomChestInventory(@NotNull String configName) {
        this(MLPSkyblock.INSTANCE.getInventoryConfigManager().get(configName));
    }

    public CustomChestInventory(@NotNull String configName, @NotNull TagResolver... resolver) {
        this(MLPSkyblock.INSTANCE.getInventoryConfigManager().get(configName), resolver);
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.config.buttonMappings().forEach((key, value) ->
                this.patternPane.bindItem(
                        key,
                        new GuiItem(value.build())
                )
        );

        this.fill();

        this.addPane(this.patternPane);
    }

    protected abstract void fill();

    @Override
    public void show(@NotNull HumanEntity humanEntity) {
        this.initialize();

        super.show(humanEntity);
    }
}
