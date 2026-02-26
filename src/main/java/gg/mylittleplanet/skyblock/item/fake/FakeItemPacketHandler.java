package gg.mylittleplanet.skyblock.item.fake;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.wrappers.BukkitConverters;
import com.comphenix.protocol.wrappers.Converters;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class FakeItemPacketHandler {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public FakeItemPacketHandler() {
        this.registerPacketListener();
    }

    private void registerPacketListener() {
        final ProtocolManager manager = ProtocolLibrary.getProtocolManager();

        manager.addPacketListener(new PacketAdapter(
                INSTANCE, ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Server.SET_SLOT)
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final Player player = event.getPlayer();
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
                if (mlpPlayer == null) return;

                final ItemStack item = event.getPacket().getItemModifier().read(0);
                final FakeItemData data = new FakeItemData(item);
                if (!data.isValid()) return;

                // Quick pre-check: will any modification even apply?
                FakeItemStackHandler.applyFakeData(mlpPlayer, data);

                if (data.isDirty()) {
                    // Only clone and modify the packet if something actually changed
                    final PacketContainer packet = event.getPacket().deepClone();
                    data.applyChanges(packet.getItemModifier().read(0));
                    event.setPacket(packet);
                    System.out.println("SET PACKET WITH FAKE DATA: " + data.getMaterial() + " x" + data.getAmount());
                } else {
                    System.out.println("NO CHANGES FOR ITEM, SKIP PACKET CLONE");
                }
            }
        });

        manager.addPacketListener(new PacketAdapter(
                INSTANCE, ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Server.WINDOW_ITEMS)
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final Player player = event.getPlayer();
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final PacketContainer packet = event.getPacket();
                final var cursorItem = packet.getItemModifier().read(0);
                removeData(cursorItem);

                packet.getItemListModifier().read(0)
                        .forEach(item -> replaceData(player, item));
            }
        });

        manager.addPacketListener(new PacketAdapter(
                INSTANCE, ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Client.WINDOW_CLICK)
        ) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                final Player player = event.getPlayer();
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final PacketContainer packet = event.getPacket();
                final var itemStack = packet.getItemModifier().read(0);
                removeData(itemStack);

                packet.getMaps(
                                Converters.passthrough(Integer.class),
                                BukkitConverters.getItemStackConverter()
                        )
                        .read(0)
                        .values()
                        .forEach(item -> removeData(item));
            }
        });

        manager.addPacketListener(new PacketAdapter(
                INSTANCE, ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Server.GAME_STATE_CHANGE)
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final PacketContainer packet = event.getPacket();
                final int reason = packet.getGameStateIDs().read(0);
                if (reason != 3) return;
                event.getPlayer().updateInventory();
            }
        });
    }

    private void replaceData(Player player, ItemStack item) {
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        final FakeItemData data = new FakeItemData(item);
        if (!data.isValid()) return;

        FakeItemStackHandler.applyFakeData(mlpPlayer, data);
        data.applyChanges(item); // set all changes to the packet ItemStack
        System.out.println("REPLACE PACKET DATA WITH FAKE DATA: " + item);
    }

    private void removeData(ItemStack item) {
        if (item.isEmpty()) return;
        item.editMeta(FakeItemStackHandler::removeFakeData);
    }
}