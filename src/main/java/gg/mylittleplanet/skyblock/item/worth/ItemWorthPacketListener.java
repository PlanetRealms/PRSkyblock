package gg.mylittleplanet.skyblock.item.worth;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import gg.mylittleplanet.commons.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class ItemWorthPacketListener {

    public ItemWorthPacketListener() {
        this.registerListener();
    }

    private void registerListener() {
        final ProtocolManager manager = ProtocolLibrary.getProtocolManager();

        // Format (in order)
        // int syncId, int revision, int slot, ItemStack stack

        manager.addPacketListener(new PacketAdapter(INSTANCE, PacketType.Play.Server.SET_SLOT) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final PacketContainer packet = event.getPacket();
                final ItemStack item = packet.getItemModifier().read(0);

                packet.getItemModifier().write(0, replaceData(item));
            }
        });

        manager.addPacketListener(new PacketAdapter(INSTANCE, PacketType.Play.Server.WINDOW_ITEMS) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final PacketContainer packet = event.getPacket();
                final List<ItemStack> items = packet.getItemListModifier().readSafely(0);

                items.replaceAll(item -> replaceData(item));

                packet.getItemListModifier().write(0, items);
            }
        });

    }

    private ItemStack replaceData(ItemStack item) {
        if (ItemWorthConfig.isBlacklisted(item))
            return item;

        final ItemStack copy = item.clone();

        final ItemMeta copyMeta = copy.getItemMeta();
        if (copyMeta == null)
            return item;

        final List<Component> newLore = copyMeta.hasLore()
                ? copyMeta.lore()
                : new ArrayList<>();
        assert newLore != null;

        final int worth = ItemWorthConfig.getMaterialWorth(copy.getType());

        ItemWorthConfig.LORE.get().forEach(line -> {
            final Component colored = ColorUtils.color(
                    line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(worth * copy.getAmount()))
            );
            newLore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        });
        copyMeta.lore(newLore);
        copy.setItemMeta(copyMeta);

        return copy;
    }
}
