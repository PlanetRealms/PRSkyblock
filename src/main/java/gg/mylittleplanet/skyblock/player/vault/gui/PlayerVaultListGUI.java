package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.skyblock.player.vault.config.PlayerVaultConfig.ListGUI;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make GUI configurable with pattern pane and filler items + actual buttons slots
public class PlayerVaultListGUI extends ChestGui {
    private final OutlinePane vaultsPane;
    private final StaticPane lockedPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;

    public PlayerVaultListGUI(@NotNull MLPPlayer player, int unlockedSlots) {
        super(
                getRows(unlockedSlots),
                ComponentHolder.of(ColorUtils.color(
                        ListGUI.TITLE.getValue()
                ))
        );

        this.vaultsPane = new OutlinePane(0, 0, 9, getRows(unlockedSlots), Pane.Priority.HIGH);
        this.lockedPane = new StaticPane(0, 0, 9, getRows(unlockedSlots), Pane.Priority.LOW);

        this.player = player;

        this.initialize();
    }

    private static int getRows(int homeCount) {
        int calculatedRows = (int) Math.ceil(homeCount / 9f) + 1; // +1 for the navigation row
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        player.getVaults().entrySet().stream()
                .map(entry -> this.getVaultButton(entry.getKey(), entry.getValue()))
                .forEach(vaultsPane::addItem);

        if (ListGUI.LOCKED_SLOT_BUTTON.getMaterial() != null && !ListGUI.LOCKED_SLOT_BUTTON.getMaterial().equals("AIR"))
            this.lockedPane.fillWith(ListGUI.LOCKED_SLOT_BUTTON.clone()
                            .builder()
                            .hideFlags()
                            .build(),
                    event -> event.setCancelled(true)
            );

        this.addPane(vaultsPane);
        this.addPane(lockedPane);
    }

    private GuiItem getVaultButton(int vaultNum, PlayerVault vault) {
        return new GuiItem(ListGUI.VAULT_BUTTON.clone()
                .setTagResolvers(
                        Placeholder.parsed("vault_num", String.valueOf(vaultNum))
                )
                .builder()
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);
                    if (!event.isLeftClick()) return;

                    final HumanEntity clicker = event.getWhoClicked();

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerVaultGUI(vault, vaultNum, clicker)
                    ));
                }
        );
    }
}
