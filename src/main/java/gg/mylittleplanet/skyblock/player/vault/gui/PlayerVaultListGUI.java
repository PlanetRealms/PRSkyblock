package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultListGUI extends ConfigChestGUI {
    private final OutlinePane vaultsPane;
    private final OutlinePane lockedPane;
    private final StaticPane optionsPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull MLPPlayer player;
    private final int unlockedVaults;

    public PlayerVaultListGUI(@NotNull MLPPlayer player) {
        super("player_vault_list");

        this.vaultsPane = new OutlinePane(9, this.getRows(), Pane.Priority.HIGH);
        this.vaultsPane.applyMask(this.mask);
        this.lockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.LOWEST);
        this.lockedPane.applyMask(this.mask);
        this.optionsPane = new StaticPane(9, this.getRows(), Pane.Priority.LOW);

        this.player = player;
        this.unlockedVaults = PermissionUtils.getAmount(player.getOnlinePlayer(), "mlp.player.vaults", 0);

        this.initialize();
    }

    protected void fill() {
        for (int i = 0; i < unlockedVaults; i++) {
            final PlayerVault vault = player.getVaults().computeIfAbsent(i + 1, k -> new PlayerVault());
            vaultsPane.addItem(this.getVaultButton(i + 1, vault));
        }

        final ConfigItemBuilder locked = this.items.get("locked").itemBuilder();
        if (locked.getMaterial() != null && !locked.getMaterial().equals("AIR")) {
            for (int i = 0; i < this.getEnabledSlotCount(this.mask); i++) {
                this.lockedPane.addItem(new GuiButton(locked.clone()
                        .builder()
                        .hideFlags()
                        .build()
                ));
            }
        }

        this.setButton(
                this.optionsPane,
                "search",
                new TagResolver[0],
                event -> {
                    final Player clicker = (Player) event.getWhoClicked();
                    clicker.sendMessage(ColorUtils.color(MLPMessages.TYPE_SEARCH_TERM_VAULT.get()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                            .onCancel(() -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new PlayerVaultListGUI(this.player).show(clicker)
                            )))
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new PlayerVaultSearchGUI(this.player, text).show(clicker)
                            )))
                            .display();
                }
        );

        this.addPane(Slot.fromIndex(0), optionsPane);
        this.addPane(Slot.fromIndex(0), vaultsPane);
        this.addPane(Slot.fromIndex(0), lockedPane);
    }

    private GuiButton getVaultButton(int vaultNum, PlayerVault vault) {
        return new GuiButton(this.items.get("vault").itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("vault_num", String.valueOf(vaultNum)),
                        Placeholder.parsed("vault_max_items", String.valueOf(PlayerVault.SIZE)),
                        Placeholder.parsed("vault_item_count", String.valueOf(vault.getContents().size()))
                )
                .builder()
                .material(vault.getIcon())
                .hideFlags()
                .build(),
                event -> {
                    event.setCancelled(true);

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        final var clicker = event.getWhoClicked();
                        clicker.closeInventory();
                        if (event.isLeftClick())
                            new PlayerVaultGUI(vault, vaultNum, player);
                        else
                            new PlayerVaultIconPickerGUI(player, vaultNum, vault).show(clicker);
                    }));
                }
        );
    }
}
