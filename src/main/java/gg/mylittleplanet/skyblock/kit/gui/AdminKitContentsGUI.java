package gg.mylittleplanet.skyblock.kit.gui;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.gui.impl.StorageGUI;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AdminKitContentsGUI extends StorageGUI implements Listener {
    private final KitConfigManager kitConfigManager = INSTANCE.getKitConfigManager();

    private final @NotNull String kitId;
    private final @NotNull KitConfig kitConfig;

    public AdminKitContentsGUI(@NotNull Player player, @NotNull String kitId, @NotNull KitConfig kitConfig) {
        super(
                INSTANCE,
                INSTANCE.getTaskScheduler(),
                null,
                kitConfig.getGuiConfig().getPattern().length * 9,
                Component.text("Kit Contents - " + kitId),
                player
        );

        this.kitId = kitId;
        this.kitConfig = kitConfig;

        final String[] pattern = kitConfig.getGuiConfig().getPattern();

        // will with already before set items
        this.getInv().setContents(kitConfig.getItems());
        final ItemStack[] contents = this.getInv().getContents();

        // fill with config items
        for (int row = 0; row < pattern.length; row++) {
            for (int col = 0; col < pattern[row].length(); col++) {
                final char c = pattern[row].charAt(col);
                final ConfigItemBuilder itemBuilder = kitConfig.getGuiConfig().getButtonMappings().get(c);
                if (itemBuilder != null) {
                    final int slot = col + (row * 9);
                    contents[slot] = itemBuilder.build();
                }
            }
        }

        this.getInv().setContents(contents);
    }

    @Override
    public void onContentChange(@Nullable ItemStack @NotNull [] itemStacks) {

    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    @Override
    public void onInvClose(InventoryCloseEvent event) {
        super.onInvClose(event);

        final ItemStack[] contents = this.getInv().getContents();
        // filter out the indexes of the config items
        final String[] pattern = kitConfig.getGuiConfig().getPattern();
        for (int row = 0; row < pattern.length; row++) {
            for (int col = 0; col < pattern[row].length(); col++) {
                final char c = pattern[row].charAt(col);
                if (kitConfig.getGuiConfig().getButtonMappings().containsKey(c)) {
                    final int slot = col + (row * 9);
                    contents[slot] = null;
                }
            }
        }

        kitConfig.setItems(contents);
        kitConfigManager.saveAction(kitId);

        event.getPlayer().sendMessage(ColorUtils.color("<green>Saved kit contents for kit: " + kitId));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    @Override
    public void onInventoryClick(InventoryClickEvent e) {
        final int slot = e.getRawSlot();
        if (slot < 0 || slot >= this.getInv().getSize()) return;

        // check if pattern has non 0 at this slot
        final String[] pattern = kitConfig.getGuiConfig().getPattern();
        final int row = slot / 9;
        final int col = slot % 9;
        if (row >= pattern.length || col >= pattern[row].length()) {
            e.setCancelled(true);
            return;
        }

        final char c = pattern[row].charAt(col);
        if (c != '0') {
            e.setCancelled(true);
            e.getWhoClicked().sendMessage(ColorUtils.color("<red>You can only modify the GUI design through config files."));
        }
    }
}
