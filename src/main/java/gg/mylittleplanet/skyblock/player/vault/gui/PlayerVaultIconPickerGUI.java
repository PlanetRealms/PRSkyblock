package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig.IconPickerGUI;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultIconPickerGUI extends ChestGui {
    private final OutlinePane pane = new OutlinePane(0, 0, 9, getRows(IconPickerGUI.ICONS.get().size()));

    private final @NotNull MLPPlayer player;
    private final @NotNull PlayerVault vault;

    public PlayerVaultIconPickerGUI(@NotNull MLPPlayer player, int vaultNum, @NotNull PlayerVault vault) {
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

        this.addPane(pane);
    }

    private GuiItem getIconButton(ConfigItemBuilder configBuilder) {
        return new GuiItem(configBuilder.clone().builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity viewer = event.getWhoClicked();
                    vault.setIconMaterial(configBuilder.builder().getMaterial());

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerVaultListGUI(player).show(viewer)
                    ));
                }
        );
    }
}
