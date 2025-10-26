package gg.mylittleplanet.skyblock.item;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import gg.mylittleplanet.skyblock.item.worth.ItemWorthConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class FakeItemPacketHandler {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public FakeItemPacketHandler() {
        this.registerListener();
    }

    private void registerListener() {
        final ProtocolManager manager = ProtocolLibrary.getProtocolManager();

        // Format (in order)
        // int syncId, int revision, int slot, ItemStack stack
        manager.addPacketListener(new PacketAdapter(
                INSTANCE,
                ListenerPriority.LOW,
                List.of(PacketType.Play.Server.SET_SLOT),
                ListenerOptions.ASYNC
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final Player player = event.getPlayer();
                final PacketContainer packet = event.getPacket();
                final ItemStack item = packet.getItemModifier().read(0);

                packet.getItemModifier().write(0, replaceData(player, item));
            }
        });

        manager.addPacketListener(new PacketAdapter(
                INSTANCE,
                ListenerPriority.LOW,
                List.of(PacketType.Play.Server.WINDOW_ITEMS),
                ListenerOptions.ASYNC
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final Player player = event.getPlayer();
                final PacketContainer packet = event.getPacket();
                final List<ItemStack> items = packet.getItemListModifier().readSafely(0);

                items.replaceAll(item -> replaceData(player, item));

                packet.getItemListModifier().write(0, items);
            }
        });
    }

    private ItemStack replaceData(Player player, ItemStack item) {
        if (ItemWorthConfig.isBlacklisted(item))
            return item;

        if (item.isEmpty()) return item;

        final ItemStack copy = item.clone();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return item;

        System.out.println("APPLY FAKE DATA TO ITEM: " + item);
        FakeItemStackHandler.applyFakeData(mlpPlayer, copy);

        return copy;
    }
}
