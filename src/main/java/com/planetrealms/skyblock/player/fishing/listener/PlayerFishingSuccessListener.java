package com.planetrealms.skyblock.player.fishing.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.skills.PlanetSkillManager;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.fishing.FishCaughtHandler;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerFishingSuccessListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerFishingLoot(PlayerFishingSuccessEvent event) {
        FishCaughtHandler.handleFishCaught(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    private void onCaughtAddPoints(PlayerFishingSuccessEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Player player = prPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (planetWorldManager.isPlanetWorld(worldName) && !planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        // FIXME add back when we have loot tables for fishing figured out!
//        final ItemStack fishItem = event.getCaughtItem();
//        final Material material = fishItem.getType();
//        final PlanetSkillConfig.PointsData points = skillManager.get(PlanetSkillType.FISHING).getPointsFromSubtype(material.name());
//
//        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
//
//        PlanetPointsUtils.addPoints(
//                planetId,
//                PlanetPointsSourceType.FISH_CAUGHT,
//                new FishCaughtContext(points.basePoints(), points.amplifiedPoints(), fishItem.getAmount(), prPlayer, fishItem.getType())
//        );
//        prPlayer.getMomentumData().renewMomentum(prPlayer, MomentumActionType.FISHING, material.name());
    }
}
