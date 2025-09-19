package gg.mylittleplanet.skyblock.kit.gui;

import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.kit.config.KitConfigManager;
import gg.mylittleplanet.toolkit.gui.impl.StorageGUI;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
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
                54,
                Component.text("Kit Contents - " + kitId),
                player
        );

        this.kitId = kitId;
        this.kitConfig = kitConfig;

        this.getInv().setContents(kitConfig.getItems());
    }

    @Override
    public void onContentChange(@Nullable ItemStack @NotNull [] itemStacks) {

    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    @Override
    public void onInvClose(InventoryCloseEvent event) {
        super.onInvClose(event);
        kitConfig.setItems(this.getInv().getContents());
        kitConfigManager.saveAction(kitId);

        event.getPlayer().sendMessage(ColorUtils.color("<green>Saved kit contents for kit: " + kitId));
    }
}
