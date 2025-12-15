package gg.mylittleplanet.skyblock.player.fishing.listener;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class FishHookStopBurningPacketListener extends PacketAdapter {

    public FishHookStopBurningPacketListener(JavaPlugin plugin) {
        super(plugin, PacketType.Play.Server.ENTITY_METADATA);
    }

    public void register() {
        ProtocolLibrary.getProtocolManager().addPacketListener(this);
    }

    public void unregister() {
        ProtocolLibrary.getProtocolManager().removePacketListener(this);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        PacketContainer packet = event.getPacket();
        int entityId = packet.getIntegers().read(0);

        var entity = event.getPlayer().getWorld().getEntities().stream()
                .filter(e -> e.getEntityId() == entityId)
                .findFirst()
                .orElse(null);

        if (entity == null || entity.getType() != EntityType.ARMOR_STAND)
            return;

        // Check if this armor stand has a FishHook passenger (lava fishing carrier)
        boolean isLavaFishingCarrier = entity.getPassengers().stream()
                .anyMatch(p -> p instanceof FishHook);

        if (!isLavaFishingCarrier)
            return;

        List<WrappedDataValue> dataValues = packet.getDataValueCollectionModifier().read(0);

        for (WrappedDataValue dataValue : dataValues) {
            if (dataValue.getIndex() == 0 && dataValue.getValue() instanceof Byte flags) {
                // Clear fire bit (0x01), keep other flags like invisible (0x20)
                byte newFlags = (byte) (flags & ~0x01);
                dataValue.setValue(newFlags);
                System.out.println("CLEARED FIRE: " + flags + " -> " + newFlags);
            }
        }
    }
}