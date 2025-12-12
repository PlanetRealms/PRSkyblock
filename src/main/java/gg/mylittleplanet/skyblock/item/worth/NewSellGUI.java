package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.gui.impl.StorageGUI;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class NewSellGUI extends StorageGUI {
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final MLPPlayer player;

    private List<ItemStack> itemsToSell = new ArrayList<>();

    public NewSellGUI(@NotNull MLPPlayer player) {
        super(
                INSTANCE,
                INSTANCE.getTaskScheduler(),
                new NewSellGUIHolder(),
                // FIXME configurable
                54,
                // FIXME configurable
                Component.text("Sell Items"),
                player.getOnlinePlayer()
        );
        this.player = player;

        sounds.get("sell-gui-open").play(player.getOnlinePlayer());
    }

    @Override
    public void onContentChange(@Nullable ItemStack @NotNull [] itemStacks) {
        itemsToSell = Arrays.stream(itemStacks)
                .filter( item -> item != null && ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) > 0)
                .toList();
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    @Override
    public void onInvClose(InventoryCloseEvent event) {
        super.onInvClose(event);

        final int totalWorth = this.getTotalWorth();
        final HumanEntity clicker = event.getPlayer();
        if (totalWorth <= 0) {
            clicker.sendMessage(ColorUtils.color(
                    MLPMessages.SELL_GUI_NOTHING_TO_SELL.get()
            ));
            sounds.get("sell-gui-nothing-to-sell").play(clicker);
            return;
        }

        player.modifyCurrencySafely(MLPEconomyType.MONEY, totalWorth);

        clicker.sendMessage(ColorUtils.color(
                MLPMessages.SELL_GUI_SOLD.get(),
                Placeholder.parsed("item_count", String.valueOf(this.itemsToSell.stream()
                        .mapToInt(ItemStack::getAmount)
                        .sum())
                ),
                Placeholder.parsed("total_worth", String.valueOf(totalWorth))
        ));
        sounds.get("sell-gui-sold").play(clicker);

        this.itemsToSell.clear();
    }

    private int getTotalWorth() {
        return this.itemsToSell.stream()
                .mapToInt(item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount())
                .sum();
    }
}
