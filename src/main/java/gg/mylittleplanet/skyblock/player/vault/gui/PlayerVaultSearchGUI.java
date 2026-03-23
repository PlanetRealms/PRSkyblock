package gg.mylittleplanet.skyblock.player.vault.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.vault.gui.config.PlayerVaultSearchGUIConfig;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerVaultSearchGUI extends ConfigChestGUI {
    private final PlayerVaultSearchGUIConfig searchConfig;
    private final PaginatedMaskPane resultsPane;
    private final StaticPane buttonsPane;
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final @NotNull MLPPlayer player;
    private final @NotNull String searchTerm;

    public PlayerVaultSearchGUI(@NotNull MLPPlayer player, @NotNull String searchTerm) {
        super("player_vault_search");
        this.searchConfig = (PlayerVaultSearchGUIConfig)super.config;
        this.resultsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.HIGH);
        this.buttonsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.player = player;
        this.searchTerm = searchTerm;

        this.initialize();
    }

    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();
        for (Map.Entry<Integer, PlayerVault> entry : this.player.getVaults().entrySet()) {
            final PlayerVault playerVault = entry.getValue();
            final Collection<ItemStack> contents = playerVault.getContents().values();
            for (ItemStack item : contents) {
                if (item == null) continue;

                final String displayName = PlainTextComponentSerializer.plainText().serialize(item.displayName());
                if (displayName.toLowerCase().contains(this.searchTerm.toLowerCase()))
                    items.add(this.getVaultItem(entry.getKey(), playerVault, item));
            }
        }

        this.resultsPane.populateWithGuiItems(items, this.mask);

        this.drawPageButtons(this.resultsPane, this.buttonsPane);
        this.addPane(Slot.fromIndex(0), this.resultsPane);
        this.addPane(Slot.fromIndex(0), this.buttonsPane);
    }

    private GuiItem getVaultItem(int vaultNum, PlayerVault vault, ItemStack itemStack) {
        final List<Component> lore = new ArrayList<>(Objects.requireNonNullElse(itemStack.lore(), Collections.emptyList()));
        final List<Component> loreToAdd = this.searchConfig.getEntryLore()
                .stream()
                .map(text -> ColorUtils.color(
                                text,
                                Placeholder.parsed("vault_num", vaultNum + "")
                        )
                        .applyFallbackStyle(TextDecoration.ITALIC.withState(false))
                )
                .toList();

        lore.addAll(loreToAdd);

        final ItemStack display = itemStack.clone();
        display.lore(lore);

        return new GuiItem(display,
                event -> {
                    event.setCancelled(true);
                    final var clicker = event.getWhoClicked();
                    clicker.closeInventory();

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerVaultGUI(vault, vaultNum, player)
                    ));
                }
        );
    }
}
