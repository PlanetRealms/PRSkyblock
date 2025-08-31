package gg.mylittleplanet.skyblock.planet.skills.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

public abstract class PlanetBaseSkillGUI extends ChestGui {

    private final Pattern pattern = new Pattern(
            "111111111",
            "100000001",
            "100000001",
            "100000001",
            "111111111"
    );
    private final PatternPane patternPane = new PatternPane(0, 0, 9, 5, this.pattern);
    protected final OutlinePane outlinePane = new OutlinePane(1, 1, 7, 3, Pane.Priority.LOW);

    public PlanetBaseSkillGUI(@NotNull String title) {
        super(5, ComponentHolder.of(ColorUtils.color(title)));
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.patternPane.bindItem(
                '1',
                new GuiItem(new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE)
                        .displayName(Component.empty())
                        .build()
                )
        );

        this.addPane(this.patternPane);
        this.addPane(this.outlinePane);
    }

    @Override
    public void show(@NotNull HumanEntity humanEntity) {
        this.fill();

        super.show(humanEntity);
    }

    protected abstract void fill();
}
