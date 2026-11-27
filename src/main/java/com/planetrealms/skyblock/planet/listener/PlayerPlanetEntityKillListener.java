package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.impl.entity_kills.EntityKillsContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.planet.mobs.event.StackableMobKillEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.momentum.MomentumActionType;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;
import com.planetrealms.skyblock.planet.activity.context.EntityKillActivityContext;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
@NotNullByDefault
public class PlayerPlanetEntityKillListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onStackedDeath(StackableMobKillEvent event) {
        final LivingEntity entity = event.getEntity();
        final World entityWorld = entity.getWorld();

        final PlanetInstance planet = planetManager.getInstanceFromWorld(entityWorld.getName());
        if (planet == null) return;

        final PRPlayer prPlayer = event.getKiller();
        if (prPlayer == null) return;

        final int amount = event.getPreviousStack() - event.getNewStack();
        this.addPoints(planet, prPlayer, entity, amount);
    }

    private void addPoints(@NotNull PlanetInstance planet,
                           @NotNull PRPlayer prPlayer,
                           @NotNull LivingEntity entity,
                           int amount) {
        final EntityType entityType = entity.getType();

        final PlanetSkillConfig.PointsData points = INSTANCE.getPlanetSkillManager()
                .get(PlanetSkillType.HUNTING)
                .getPointsFromSubtype(entityType.name());

        final PlanetData planetData = planet.getPlanetData();
        planetData.addPoints(
                PlanetPointsSourceType.ENTITY_KILLS,
                new EntityKillsContext(points.basePoints() * amount, points.amplifiedPoints() * amount, amount, prPlayer, entityType)
        );

        if (points.basePoints() > 0)
            prPlayer.getMomentumData().renewMomentum(prPlayer, MomentumActionType.HUNTING, entityType.name());

        final Player onlinePlayer = prPlayer.getOnlinePlayer();
        if (onlinePlayer != null) {
            final ItemStack mainHand = onlinePlayer.getInventory().getItemInMainHand();
            final boolean bareHands = mainHand.getType().isAir();
            final Material weapon = bareHands ? null : mainHand.getType();
            planetData.recordActivity(new EntityKillActivityContext(entityType, weapon, bareHands, amount));
        }

        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new GrindingActionAbilityExecutionContext(PlanetSkillType.HUNTING, new PlayerActionContext(prPlayer));
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed
            PetAbilities.REGISTRY.GRINDING_ACTION.handle(execution);
        }
    }
}
