package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsContext;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillConfig;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.mobs.event.StackableMobKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.MomentumActionType;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetEntityKillListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onStackedDeath(StackableMobKillEvent event) {
        final LivingEntity entity = event.getEntity();
        final World entityWorld = entity.getWorld();

        final PlanetInstance planet = planetManager.getInstanceFromWorld(entityWorld.getName());
        if (planet == null) return;

        final MLPPlayer mlpPlayer = event.getKiller();
        if (mlpPlayer == null) return;

        final int amount = event.getPreviousStack() - event.getNewStack();
        this.addPoints(planet, mlpPlayer, entity, amount);
    }

    private void addPoints(@NotNull PlanetInstance planet,
                           @NotNull MLPPlayer mlpPlayer,
                           @NotNull LivingEntity entity,
                           int amount) {
        final EntityType entityType = entity.getType();

        final PlanetSkillConfig.PointsData points = INSTANCE.getPlanetSkillManager()
                .get(PlanetSkillType.SLAYING)
                .getPointsFromSubtype(entityType.name());

        final PlanetData planetData = planet.getPlanetData();
        planetData.addPoints(
                PlanetPointsSourceType.ENTITY_KILLS,
                new EntityKillsContext(points.basePoints() * amount, points.amplifiedPoints() * amount, amount, mlpPlayer, entityType)
        );

        if (points.basePoints() > 0)
            mlpPlayer.getMomentumData().renewMomentum(mlpPlayer, MomentumActionType.SLAYING, entityType.name());

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new GrindingActionAbilityExecutionContext(PlanetSkillType.SLAYING, new PlayerActionContext(mlpPlayer));
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed
            PetAbilities.REGISTRY.GRINDING_ACTION.handle(execution);
        }
    }
}
