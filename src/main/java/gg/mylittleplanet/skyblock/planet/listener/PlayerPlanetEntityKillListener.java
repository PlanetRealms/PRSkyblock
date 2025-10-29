package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.MobStackerManager;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.MobStackKillEvent;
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
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetEntityKillListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onEntityDeath(EntityDeathEvent event) {
        final LivingEntity entity = event.getEntity();
        final World entityWorld = entity.getWorld();
        if (!(event.getDamageSource().getCausingEntity() instanceof Player killer)) return;

        final PlanetInstance planet = planetManager.getInstanceFromWorld(entityWorld.getName());
        if (planet == null) return;

        if (MobStackerManager.getStackedMobs(entity) > 1) return; // don't handle stacked mobs

        final MLPPlayer mlpPlayer = playerManager.getFromCache(killer.getUniqueId());
        this.addPoints(planet, mlpPlayer, entity, 1);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onStackedDeath(MobStackKillEvent event) {
        final LivingEntity entity = event.getEntity();
        final World entityWorld = entity.getWorld();

        final PlanetInstance planet = planetManager.getInstanceFromWorld(entityWorld.getName());
        if (planet == null) return;

        final MLPPlayer mlpPlayer = event.getKiller();
        if (mlpPlayer == null) return;

        this.addPoints(planet, mlpPlayer, entity, event.getPreviousStack() - event.getNewStack());
    }

    private void addPoints(@NotNull PlanetInstance planet,
                           @NotNull MLPPlayer mlpPlayer,
                           @NotNull LivingEntity entity,
                           int amount) {
        final EntityType entityType = entity.getType();

        final double points = INSTANCE.getPlanetSkillManager()
                .get(PlanetSkillType.SLAYING)
                .getPointsFromSubtype(entityType.name()) * amount;

        final PlanetData planetData = planet.getPlanetData();
        planetData.addPoints(
                PlanetPointsSourceType.ENTITY_KILLS,
                new EntityKillsContext(points, amount, mlpPlayer, entityType)
        );
        mlpPlayer.getMomentumData().renewMomentum(mlpPlayer, MomentumActionType.SLAYING, entityType.name());
    }
}
