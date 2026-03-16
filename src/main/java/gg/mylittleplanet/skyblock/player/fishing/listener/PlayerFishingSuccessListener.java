package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPointsUtils;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillManager;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.fishing.FishCaughtHandler;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerFishingSuccessEvent;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerFishingSuccessListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onPlayerFishingLoot(PlayerFishingSuccessEvent event) {
        FishCaughtHandler.handleFishCaught(event);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onCaughtAddPoints(PlayerFishingSuccessEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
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
                new FishCaughtContext(points.basePoints(), points.amplifiedPoints(), fishItem.getAmount(), mlpPlayer, fishItem.getType())
        );
        mlpPlayer.getMomentumData().renewMomentum(mlpPlayer, MomentumActionType.FISHING, material.name());
    }
}
