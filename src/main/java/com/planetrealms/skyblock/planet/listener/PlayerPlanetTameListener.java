package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.impl.mobs_tamed.MobsTamedContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.momentum.MomentumActionType;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTameEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetTameListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onTame(EntityTameEvent event) {
        if (!(event.getOwner() instanceof Player player)) return;

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(event.getEntity().getWorld().getName());
        if (planet == null || !planet.getPlanetId().equals(this.playerManager.getPlanetIdForPlayer(player.getUniqueId())))
            return;
        if (!planet.contains(event.getEntity().getLocation().toVector(), true)) return;

        final EntityType type = event.getEntityType();
        final PlanetSkillConfig.PointsData points = INSTANCE.getPlanetSkillManager()
                .get(PlanetSkillType.TAMING)
                .getPointsFromSubtype(type.name());
        if (points.basePoints() <= 0) return;

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        planet.getPlanetData().addPoints(
                PlanetPointsSourceType.MOBS_TAMED,
                new MobsTamedContext(points.basePoints(), points.amplifiedPoints(), 1, prPlayer, type)
        );
        prPlayer.getMomentumData().renewMomentum(prPlayer, MomentumActionType.TAMING, type.name());
    }
}
