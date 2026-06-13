package com.planetrealms.skyblock.player.vault.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.vault.gui.config.PlayerVaultSearchGUIConfig;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.vault.PlayerVault;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerVaultSearchGUI extends ConfigChestGUI {
    private final PlayerVaultSearchGUIConfig searchConfig;
    private final PaginatedMaskPane resultsPane;
    private final StaticPane buttonsPane;
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final @NotNull PRPlayer player;
    private final @NotNull String searchTerm;

    public PlayerVaultSearchGUI(@NotNull PRPlayer player, @NotNull String searchTerm) {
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
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new PlayerVaultGUI(vault, vaultNum, player)
                    ));
                }
        );
    }
}
