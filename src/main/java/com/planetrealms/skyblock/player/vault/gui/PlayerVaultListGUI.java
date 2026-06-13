package com.planetrealms.skyblock.player.vault.gui;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.callback.ChatCallback;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.vault.PlayerVault;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerVaultListGUI extends ConfigChestGUI {
    private final OutlinePane vaultsPane;
    private final OutlinePane lockedPane;
    private final StaticPane optionsPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final @NotNull PRPlayer player;
    private final int unlockedVaults;

    public PlayerVaultListGUI(@NotNull PRPlayer player) {
        super("player_vault_list");

        this.vaultsPane = new OutlinePane(9, this.getRows(), Pane.Priority.HIGH);
        this.vaultsPane.applyMask(this.mask);
        this.lockedPane = new OutlinePane(9, this.getRows(), Pane.Priority.LOWEST);
        this.lockedPane.applyMask(this.mask);
        this.optionsPane = new StaticPane(9, this.getRows(), Pane.Priority.LOW);

        this.player = player;
        this.unlockedVaults = PermissionUtils.getAmount(player.getOnlinePlayer(), "pr.player.vaults", 0);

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
                    clicker.sendMessage(ColorUtils.color(PRMessages.TYPE_SEARCH_TERM_VAULT.get()));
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
