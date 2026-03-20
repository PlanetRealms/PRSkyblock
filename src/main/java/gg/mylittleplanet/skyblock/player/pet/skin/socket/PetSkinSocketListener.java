package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PetSkinSocketListener implements Listener {
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler(priority = EventPriority.LOWEST)
    private void onPetInteract(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick()) return;
        final Player player = event.getPlayer();
        final var item = event.getItem();
        if (item == null) return;
        final PetSkinSocket petSkinSocket = PetSkinSocketItem.fromItem(item);
        if (petSkinSocket == null) return;

        // not enough shards applied yet
        if (petSkinSocket.config().requiredShardAmount() > petSkinSocket.appliedShardIds().size())
            return;

        // open the socket and give out loot
        event.setCancelled(true);

        final var itemLoot = petSkinSocket.getRandomLoot();
        if (itemLoot == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to get loot for pet socket with id " + petSkinSocket.config().id()
            );
            return;
        }

        final var playerInv = player.getInventory();
        if (!playerInv.removeItem(item).isEmpty()) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to remove pet socket item from player inventory for player " + player.getUniqueId()
            );
            return;
        }

        playerInv.addItem(itemLoot);

        // FIXME play sound and send msg
        player.sendMessage("loot haha");
    }
}
