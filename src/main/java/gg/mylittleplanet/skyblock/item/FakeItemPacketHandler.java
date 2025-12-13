package gg.mylittleplanet.skyblock.item;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.BukkitConverters;
import com.comphenix.protocol.wrappers.Converters;
import gg.mylittleplanet.skyblock.item.worth.ItemWorthConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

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
                ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Server.SET_SLOT),
                ListenerOptions.ASYNC
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                final Player player = event.getPlayer();
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final PacketContainer packet = event.getPacket();
                System.out.println("SET_SLOT = " + packet.getIntegers().read(1));
                final var itemStack = packet.getItemModifier().read(0);
                replaceData(player, itemStack);
                System.out.println("SET_SLOT ITEM = " + itemStack);
            }
        });

        manager.addPacketListener(
                new PacketAdapter(
                        INSTANCE,
                        ListenerPriority.HIGHEST,
                        List.of(PacketType.Play.Server.WINDOW_ITEMS),
                        ListenerOptions.ASYNC
                ) {
                    @Override
                    public void onPacketSending(PacketEvent event) {
                        final Player player = event.getPlayer();
                        if (player.getGameMode() == GameMode.CREATIVE) return;

                        final PacketContainer packet = event.getPacket();
                        System.out.println("WINDOW_ITEMS = " + packet.getIntegers().read(1));
                        final List<ItemStack> items = packet.getItemListModifier().read(0);
                        items.forEach(item -> replaceData(player, item));
                        System.out.println("WINDOW_ITEMS ITEMS = " + items);
                        final var itemStack = packet.getItemModifier().read(0);
                        removeData(player, itemStack);
                        System.out.println("WINDOW_ITEMS CARRIED = " + itemStack);
                    }
                }
        );

        manager.addPacketListener(new PacketAdapter(
                INSTANCE,
                ListenerPriority.HIGHEST,
                List.of(PacketType.Play.Client.WINDOW_CLICK),
                ListenerOptions.ASYNC
        ) {
            @SuppressWarnings("unchecked")
            @Override
            public void onPacketReceiving(PacketEvent event) {
                final Player player = event.getPlayer();
                if (player.getGameMode() == GameMode.CREATIVE) return;

                final PacketContainer packet = event.getPacket();
                System.out.println("WINDOW_CLICK = " + packet.getIntegers().read(1));
                final var itemStack = packet.getItemModifier().read(0);
                removeData(player, itemStack);
                System.out.println("WINDOW_CLICK CARRIED = " + itemStack);

                StructureModifier<Map<Integer, ItemStack>> modifier = packet
                        .getModifier()
                        .withType(
                                Map.class,
                                BukkitConverters.getMapConverter(
                                        Converters.passthrough(Integer.class),
                                        BukkitConverters.getItemStackConverter()
                                )
                        );

                Map<Integer, ItemStack> changedSlots = modifier.read(0);
                changedSlots.values().forEach(item -> removeData(player, item));
                System.out.println("WINDOW_CLICK ITEMS = " + packet
                        .getModifier()
                        .withType(
                                Map.class,
                                BukkitConverters.getMapConverter(
                                        Converters.passthrough(Integer.class),
                                        BukkitConverters.getItemStackConverter()
                                )
                        ).read(0)
                );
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

                // Revert all fake items
                player.updateInventory();
            }
        });
    }

    private void replaceData(Player player, ItemStack item) {
        if (item.isEmpty()) return;

        final var material = item.getType();
        final var meta = item.getItemMeta();

        if (ItemWorthConfig.isBlacklisted(material, meta))
            return;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        FakeItemStackHandler.applyFakeData(mlpPlayer, new FakeItemData(item.getAmount(), material, meta));
        item.setItemMeta(meta);
    }

    private void removeData(Player player, ItemStack item) {
        if (item.isEmpty()) return;

        final var meta = item.getItemMeta();

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        if (mlpPlayer == null) return;

        FakeItemStackHandler.removeFakeData(mlpPlayer, meta);
        item.setItemMeta(meta);
    }
}
