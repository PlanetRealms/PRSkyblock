package com.planetrealms.skyblock.kit.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class KitContentsGUI extends ConfigChestGUI {
    private final StaticPane itemPane;
    private final StaticPane backPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final @NotNull KitConfig kitConfig;

    public KitContentsGUI(@NotNull KitConfig kitConfig) {
        super(kitConfig.getGuiConfig());

        this.itemPane = new StaticPane(9, this.getRows());
        this.backPane = new StaticPane(9, this.getRows());

        this.kitConfig = kitConfig;

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setBackButton();

        for (int i = 0; i < kitConfig.getItems().length; i++) {
            final ItemStack item = kitConfig.getItems()[i];
            if (item == null) continue;

            final GuiItem guiItem = new GuiItem(item, event -> event.setCancelled(true));
            this.itemPane.addItem(guiItem, Slot.fromIndex(i));
        }

        this.addPane(Slot.fromIndex(0), this.itemPane);
        this.addPane(Slot.fromIndex(0), this.backPane);
    }

    private void setBackButton() {
        final GUIConfig.GUIButton backButton = this.items.get("back");
        final GuiButton guiItem = new GuiButton(backButton.itemBuilder()
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity clicker = event.getWhoClicked();
                    final PRPlayer player = playerManager.getFromCache(clicker.getUniqueId());

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new KitsGUI(player).show(clicker)
                    ));
                }
        );

        for (int slot : backButton.slots())
            this.backPane.addItem(guiItem, Slot.fromIndex(slot));

    }
}
