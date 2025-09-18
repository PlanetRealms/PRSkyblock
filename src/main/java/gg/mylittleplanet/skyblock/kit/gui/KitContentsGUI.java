package gg.mylittleplanet.skyblock.kit.gui;

import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME finish this
// FIXME add admin gui and cmd
// FIXME add admin cmd to reset the time cooldown of a kit or all kits for a player
// FIXME add back button
public class KitContentsGUI extends ConfigChestGUI {
    private final OutlinePane outlinePane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull KitConfig kitConfig;

    public KitContentsGUI(@NotNull KitConfig kitConfig) {
        // FIXME add config file
        super("kit_contents");

        this.outlinePane = new OutlinePane(0, 0, 9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.kitConfig = kitConfig;

        this.initialize();
    }

    @Override
    protected void fill() {
    }
}
