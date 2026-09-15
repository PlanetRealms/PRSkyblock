package com.planetrealms.skyblock.player.vault.gui;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.vault.PlayerVault;
import com.planetrealms.skyblock.player.vault.config.PlayerVaultConfig.IconPickerGUI;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerVaultIconPickerGUI extends ChestGui {
    private final OutlinePane pane = new OutlinePane(9, getRows(IconPickerGUI.ICONS.get().size()));

    private final @NotNull PRPlayer player;
    private final @NotNull PlayerVault vault;

    public PlayerVaultIconPickerGUI(@NotNull PRPlayer player, int vaultNum, @NotNull PlayerVault vault) {
        super(
                getRows(IconPickerGUI.ICONS.get().size()),
                ComponentHolder.of(ColorUtils.color(
                        IconPickerGUI.TITLE.get(),
                        Placeholder.parsed("pv_num", String.valueOf(vaultNum))
                ))
        );

        this.player = player;
        this.vault = vault;

        this.initialize();
    }

    private static int getRows(int materials) {
        return (int) Math.ceil((double) materials / 9);
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        for (ConfigItemBuilder configBuilder : IconPickerGUI.ICONS.get())
            pane.addItem(this.getIconButton(configBuilder));

        this.addPane(Slot.fromIndex(0), pane);
    }

    private GuiItem getIconButton(ConfigItemBuilder configBuilder) {
        return GuiButton.of(
                configBuilder.clone().builder()
                        .hideFlags(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity viewer = event.getWhoClicked();
                    vault.setIcon(configBuilder.builder().getMaterial());

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerVaultListGUI(player).show(viewer)
                    ));
                }
        );
    }
}
