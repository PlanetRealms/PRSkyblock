package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillSubtypeConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetEntityKillListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBreakBlock(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final World entityWorld = entity.getWorld();
        if (!(event.getDamageSource().getCausingEntity() instanceof Player killer)) return;

        final PlanetInstance planet = planetManager.getInstanceFromWorld(entityWorld.getName());
        if (planet == null) return;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(killer.getUniqueId());

        final EntityType entityType = entity.getType();
        final PlanetSkillSubtypeConfig config = INSTANCE.getPlanetSkillManager().get(PlanetSkillType.SLAYING).subtypeConfigs().get(entityType.name());

        final int points = config != null
                ? config.points()
                : 0;
        final PlanetData planetData = planet.getPlanetData();
        planetData.addPoints(
                PlanetPointsSourceType.ENTITY_KILLS,
                new EntityKillsContext(points, 1, mlpPlayer, entityType)
        );
        mlpPlayer.getMomentumData().renewMomentum(MomentumActionType.SLAYING, entityType.name());
    }
}
