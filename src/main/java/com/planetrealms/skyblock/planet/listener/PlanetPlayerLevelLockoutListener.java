package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetPlayerLevelLockoutListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.hasItem()) return;
        final ItemStack itemStack = event.getItem();
        assert itemStack != null;

        final Material type = itemStack.getType();
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) return;

        final Player player = event.getPlayer();

        final UUID planetId = playerManager.getPlanetIdForPlayer(player.getUniqueId());
        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (remotePlanetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    player,
                    "Planet data not found for planetId: " + planetId + " when checking level lockout for player: " + player.getName()
            );
            return;
        }
        
        final String requiredRegion = remotePlanetData.getPlanetConfig().regionsConfig().getRequiredRegion(type, itemMeta);
        if (requiredRegion == null || remotePlanetData.getUnlockedRegions().contains(requiredRegion)) return;

        player.sendMessage(ColorUtils.color(
                PRMessages.ITEM_LOCKED_OUT.get(),
                Placeholder.parsed("region", requiredRegion)
        ));
        INSTANCE.getSounds().get("item-locked-out").play(player);

        event.setCancelled(true);
    }
}
