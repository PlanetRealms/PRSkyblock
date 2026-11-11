package com.planetrealms.skyblock.player.pet.skin.socket;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PetSkinSocketListener implements Listener {
    private final PRSounds sounds = INSTANCE.getSounds();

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
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to get loot for pet socket with id " + petSkinSocket.getConfig().id()
            );
            return;
        }

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().get(player);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    player,
                    "Player data unavailable while redeeming pet socket"
            );
            return;
        }

        final var playerInv = player.getInventory();
        if (!playerInv.removeItem(item).isEmpty()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PET_SOCKET,
                    "Failed to remove pet socket item from player inventory for player " + player.getUniqueId()
            );
            return;
        }

        PlayerItemDelivery.deliver(prPlayer, List.of(itemLoot));

        player.sendMessage(ColorUtils.color(
                PRMessages.PET_SOCKET_LOOT.get(),
                Placeholder.component("loot", itemLoot.displayName())
        ));
        sounds.get("pet-socket-loot").play(player);
    }
}
