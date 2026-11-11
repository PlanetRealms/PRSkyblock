package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.block.BlockBreakHandler;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenContext;
import com.planetrealms.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedContext;
import com.planetrealms.skyblock.planet.points.source.impl.logs_chopped.LogsChoppedContext;
import com.planetrealms.skyblock.planet.skills.PlanetSkillConfig;
import com.planetrealms.skyblock.planet.skills.PlanetSkillManager;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.momentum.MomentumActionType;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetBreakBlockListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillManager skillManager = INSTANCE.getPlanetSkillManager();

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.HIGH, this::onBreakBlock);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBreakBlock(BlockBreakEvent event) {
        final Player player = event.getPlayer();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        final Block block = event.getBlock();
        if (!this.passBlockBreak(player, event, block))
            return;

        final PlanetData planetData = planet.getPlanetData();
        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());

        // might need to do internally if it becomes a performance issue bcs of additional event calls
        final PlayerPlanetBlockBreakEvent playerEvent = new PlayerPlanetBlockBreakEvent(planet, prPlayer, block, event.isDropItems());
        if (!playerEvent.callEvent()) {
            event.setCancelled(true);
            return;
        }

        event.setDropItems(playerEvent.isDropItems());

        if (planet.isPlayerOwnedBlock(block)) {
            planet.removePlayerOwnedBlock(block);
            return;
        }

        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();

        final MomentumData momentumData = prPlayer.getMomentumData();
        final Material material = block.getType();
        final PlanetSkillConfig.PointsData pointData = this.skillManager.get(PlanetSkillType.MINING)
                .getPointsFromSubtype(material.name());

        planetData.addPoints(
                PlanetPointsSourceType.BLOCKS_BROKEN,
                new BlocksBrokenContext(pointData.basePoints(), pointData.amplifiedPoints(), 1, prPlayer, material)
        );
        if (pointData.basePoints() > 0) {
            momentumData.renewMomentum(prPlayer, MomentumActionType.MINING, material.name());
            this.grindAction(prPlayer, petInstance, PlanetSkillType.MINING);
        }
        
        final PlanetSkillConfig.PointsData woodPoints = this.skillManager.get(PlanetSkillType.WOODCUTTING)
                .getPointsFromSubtype(material.name());

        if (woodPoints.basePoints() > 0) {
            planetData.addPoints(
                    PlanetPointsSourceType.LOGS_CHOPPED,
                    new LogsChoppedContext(woodPoints.basePoints(), woodPoints.amplifiedPoints(), 1, prPlayer, material)
            );
            momentumData.renewMomentum(prPlayer, MomentumActionType.WOODCUTTING, material.name());
            this.grindAction(prPlayer, petInstance, PlanetSkillType.WOODCUTTING);
        }

        final PlanetSkillConfig.PointsData cropPoints = this.skillManager.get(PlanetSkillType.FARMING)
                .getPointsFromSubtype(material.name());

        if (block.getBlockData() instanceof Ageable ageable && ageable.getAge() != ageable.getMaximumAge()) return;

        planetData.addPoints(
                PlanetPointsSourceType.CROPS_FARMED,
                new CropsFarmedContext(cropPoints.basePoints(), cropPoints.amplifiedPoints(), 1, prPlayer, material)
        );

        if (cropPoints.basePoints() > 0) {
            momentumData.renewMomentum(prPlayer, MomentumActionType.FARMING, material.name());
            this.grindAction(prPlayer, petInstance, PlanetSkillType.FARMING);
        }
    }

    private void grindAction(PRPlayer prPlayer, PlayerPetInstance petInstance, PlanetSkillType skillType) {
        if (petInstance == null) return;

        final var context = new GrindingActionAbilityExecutionContext(skillType, new PlayerActionContext(prPlayer));
        final var execution = new PetAbilityExecution(context, petInstance);

        // ability was executed
        PetAbilities.REGISTRY.GRINDING_ACTION.handle(execution);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onBucketFill(PlayerBucketFillEvent event) {
        final Player player = event.getPlayer();
        final Block block = event.getBlock();
        if (!this.passBlockBreak(player, event, block)) return;

        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (planet.isPlayerOwnedBlock(block)) {
            planet.removePlayerOwnedBlock(block);
            return;
        }
    }

    private boolean passBlockBreak(Player player, Cancellable event, Block block) {
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return false;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_YOUR_PLANET.get()));
            PRSkyblock.INSTANCE.getSounds().get("planet-not-your-planet").play(player);
            event.setCancelled(true);
            return false;
        }

        if (!planet.contains(block)) {
            event.setCancelled(true);
            return false;
        }

        final PlanetData planetData = planet.getPlanetData();
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetData,
                PlanetMemberSettingImpl.BREAK_BLOCKS
        )) {
            event.setCancelled(true);
            return false;
        }

        return true;
    }
}
