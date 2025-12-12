package gg.mylittleplanet.skyblock.item;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import gg.mylittleplanet.skyblock.item.worth.ItemWorthConfig;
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
                if (player.getGameMode() == GameMode.CREATIVE) return;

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
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final PacketContainer packet = event.getPacket();
                final List<ItemStack> items = packet.getItemListModifier().readSafely(0);

                items.replaceAll(item -> replaceData(player, item));

                packet.getItemListModifier().write(0, items);
            }
        });

        // need to listen to gamemode changes on protocol level
        // so we can run before the fake item packets are sent
        // also in creative the item lore packets work differently and are
        // not sent so the lores started duping when then switching back from creative
        manager.addPacketListener(new PacketAdapter(
                INSTANCE,
                ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Server.GAME_STATE_CHANGE),
                ListenerOptions.ASYNC
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final PacketContainer packet = event.getPacket();

                final int reason = packet.getGameStateIDs().read(0);
                // 3 = gamemode change
                // https://minecraft.wiki/w/Java_Edition_protocol/Packets#Game_Event
                if (reason != 3) return;

                final Player player = event.getPlayer();
                final int newGameModeId = packet.getFloat().read(0).intValue();
                final GameMode newGameMode = GameMode.getByValue(newGameModeId);

                final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
                if (mlpPlayer == null) return;

                // Revert all fake items
                player.updateInventory();
            }
        });
    }

    private ItemStack replaceData(Player player, ItemStack item) {
        final ItemStack copy = item.clone();
        final var material = item.getType();
        final var meta = item.getItemMeta();

        if (ItemWorthConfig.isBlacklisted(material, meta))
            return item;

        if (item.isEmpty()) return item;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return item;

        FakeItemStackHandler.applyFakeData(mlpPlayer, new FakeItemData(copy.getAmount(), material, meta));
        copy.setItemMeta(meta);

        return copy;
    }
}
