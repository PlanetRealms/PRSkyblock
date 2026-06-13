package com.planetrealms.skyblock.player.fishing.listener;

import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.points.PlanetPointsUtils;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.impl.fish_caught.FishCaughtContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillManager;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.fishing.FishCaughtHandler;
import com.planetrealms.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import com.planetrealms.skyblock.player.momentum.MomentumActionType;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerFishingSuccessListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerFishingLoot(PlayerFishingSuccessEvent event) {
        FishCaughtHandler.handleFishCaught(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onCaughtAddPoints(PlayerFishingSuccessEvent event) {
        final PRPlayer PRPlayer = event.getPlayer();
        final Player player = PRPlayer.getOnlinePlayer();
        if (player == null) return;
        final UUID playerId = player.getUniqueId();

        final String worldName = player.getWorld().getName();
        if (planetWorldManager.isPlanetWorld(worldName) && !planetManager.isPlanetWorldOfPlayer(playerId, worldName)) return;

        final Item fish = event.getCaughtItem();
        final ItemStack fishItem = fish.getItemStack();
        final Material material = fishItem.getType();
        final PlanetSkillConfig.PointsData points = skillManager.get(PlanetSkillType.FISHING).getPointsFromSubtype(material.name());

        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

        PlanetPointsUtils.addPoints(
                planetId,
                PlanetPointsSourceType.FISH_CAUGHT,
                new FishCaughtContext(points.basePoints(), points.amplifiedPoints(), fishItem.getAmount(), PRPlayer, fishItem.getType())
        );
        PRPlayer.getMomentumData().renewMomentum(PRPlayer, MomentumActionType.FISHING, material.name());
    }
}
