package gg.mylittleplanet.skyblock.player.fishing;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class EntityFirePacketUtil {

    public static void sendNoFireMetadata(Entity entity, Player viewer) {
        PacketContainer packet = new PacketContainer(PacketType.Play.Server.ENTITY_METADATA);
        
        // Set entity ID
        packet.getIntegers().write(0, entity.getEntityId());
        
        // Create metadata with fire flag cleared
        List<WrappedDataValue> dataValues = new ArrayList<>();
        dataValues.add(new WrappedDataValue(
                0,  // Index 0 = shared entity flags
                WrappedDataWatcher.Registry.get(Byte.class),
                (byte) 0  // All flags cleared (including fire)
        ));
        
        packet.getDataValueCollectionModifier().write(0, dataValues);
        
        try {
            ProtocolLibrary.getProtocolManager().sendServerPacket(viewer, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}