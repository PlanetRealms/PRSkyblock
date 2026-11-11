package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.impl.items_smelted.ItemsSmeltedContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.momentum.MomentumActionType;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceExtractEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetSmeltListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    // Award points when the player collects finished items from a furnace, smoker or blast furnace.
    @EventHandler(priority = EventPriority.MONITOR)
    private void onFurnaceExtract(FurnaceExtractEvent event) {
        final Player player = event.getPlayer();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(event.getBlock().getWorld().getName());
        if (planet == null || !planet.getPlanetId().equals(this.playerManager.getPlanetIdForPlayer(player.getUniqueId())))
            return;
        if (!planet.contains(event.getBlock())) return;

        final Material material = event.getItemType();
        final int amount = event.getItemAmount();
        if (amount <= 0) return;

        final PlanetSkillConfig.PointsData points = INSTANCE.getPlanetSkillManager()
                .get(PlanetSkillType.SMELTING)
                .getPointsFromSubtype(material.name());
        if (points.basePoints() <= 0) return;

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        planet.getPlanetData().addPoints(
                PlanetPointsSourceType.ITEMS_SMELTED,
                new ItemsSmeltedContext(points.basePoints() * amount, points.amplifiedPoints() * amount, amount, prPlayer, material)
        );
        prPlayer.getMomentumData().renewMomentum(prPlayer, MomentumActionType.SMELTING, material.name());
    }
}
