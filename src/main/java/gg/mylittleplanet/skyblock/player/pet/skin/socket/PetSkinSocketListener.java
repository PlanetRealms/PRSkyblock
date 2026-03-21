package gg.mylittleplanet.skyblock.player.pet.skin.socket;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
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
        if (petSkinSocket.getConfig().requiredShardAmount() > petSkinSocket.getAppliedShardIds().size())
            return;

        // open the socket and give out loot
        event.setCancelled(true);

        final var itemLoot = petSkinSocket.getRandomLoot();
        if (itemLoot == null) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to get loot for pet socket with id " + petSkinSocket.getConfig().id()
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

        player.sendMessage(ColorUtils.color(
                MLPMessages.PET_SOCKET_LOOT.get(),
                Placeholder.component("loot", itemLoot.displayName())
        ));
        sounds.get("pet-socket-loot").play(player);
    }
}
