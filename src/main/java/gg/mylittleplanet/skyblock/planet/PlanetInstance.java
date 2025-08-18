package gg.mylittleplanet.skyblock.planet;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlanetActionContext;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradeResult;
import gg.mylittleplanet.skyblock.planet.upgrade.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Represents a running instance of a planet.
 */
@RequiredArgsConstructor
@Getter
public class PlanetInstance {
    private final @NotNull SlimeWorldInstance worldInstance;
    // is not the instance here because the instance can be invalided from the cache,
    // so we want to always get the planet data from the manager
    private final @NotNull UUID planetId;

    public @NotNull PlanetData getPlanetData() {
        return INSTANCE.getPlanetDataManager().getOrThrow(planetId);
    }

    /**
     * Returns the saved player location for the given player ID.
     * If no saved location is found, it returns the world's spawn location.
     *
     * @param playerId the UUID of the player
     * @return the saved player location, or the world's spawn location if not found
     */
    public @Nullable Location getSavedPlayerLocation(@NotNull UUID playerId) {
        final LocationData locationData = this.getPlanetData().getSavedPlayerLocations().get(playerId);
        return locationData != null
                ? locationData.toBukkitLocation()
                : null;
    }

    /**
     * Joins the player to the planet, teleporting them to their saved location
     * or the planet's home if no saved location exists.
     *
     * @param player      the player to join the planet
     * @param teleportLoc the location to teleport the player to, can be null
     */
    public void joinPlayer(@NotNull Player player, @Nullable Location teleportLoc) {
        final UUID playerId = player.getUniqueId();
        final @Nullable Location savedLocation = this.getSavedPlayerLocation(playerId);
        final Location tpLoc = teleportLoc != null
                ? teleportLoc
                : Objects.requireNonNullElseGet(
                savedLocation,
                () -> this.getPlanetData().getPlanetHomeLocation().toBukkitLocation()
        );
        player.teleportAsync(tpLoc);
        INSTANCE.getSounds().get("planet-home").play(player);
    }

    /**
     * Warps the player to the planet's home location.
     *
     * @param player the player to warp
     */
    public void warpPlayer(@NotNull Player player) {
        final LocationData planetHome = this.getPlanetData().getPlanetHomeLocation();
        final @Nullable Location homeLoc = planetHome.toBukkitLocation();
        player.teleportAsync(homeLoc);
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        return this.getPlanetData().getOnlineMembers(includeOwner);
    }

    public @NotNull CompletableFuture<@NotNull PlanetUpgradeResult> upgradeIslandSizeAsync(@NotNull MLPPlayer initiator) {
        final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
        final PlanetData planetData = this.getPlanetData();
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;

        if (nextUpgrade > upgradeConfig.getMaxUpgrade())
            return CompletableFuture.completedFuture(PlanetUpgradeResult.MAX_SIZE_REACHED);

        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        // check requirements
        boolean anyNotMet = false;

        final RemotePlanetRequirementContext requirementContext = new RemotePlanetRequirementContext(initiator, RemotePlanetData.of(this));
        for (final ActionRequirement requirement : upgrade.requirements()) {
            if (!requirement.isMet(requirementContext)) {
                anyNotMet = true;
                actionManager.runAction(
                        new PlanetActionContext(initiator, this),
                        requirement.getNotMetActions(),
                        new HashMap<>()
                );
            }
        }
        if (anyNotMet)
            return CompletableFuture.completedFuture(PlanetUpgradeResult.REQUIREMENTS_NOT_MET);

        final CompletableFuture<PlanetUpgradeResult> future = new CompletableFuture<>();
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final Clipboard clipboard = upgrade.schematic();
            final World bukkitWorld = worldInstance.getBukkitWorld();
            final Location spawnLoc = bukkitWorld.getSpawnLocation().clone();
            final com.sk89q.worldedit.world.World adaptedWorld = BukkitAdapter.adapt(worldInstance.getBukkitWorld());

            // paste he schematic at the spawn location of the world
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(adaptedWorld)) {
                final Operation operation = new ClipboardHolder(clipboard)
                        .createPaste(editSession)
                        .to(BlockVector3.at(spawnLoc.getBlockX(), spawnLoc.getBlockY(), spawnLoc.getBlockZ()))
                        .ignoreAirBlocks(true)
                        .copyBiomes(true)
                        .copyEntities(true)
                        .build();

                try {
                    Operations.complete(operation);
                } catch (WorldEditException e) {
                    ErrorLog.unexpectedError(initiator.getOnlinePlayer(), "Failed to paste upgrade schematic for planet: " + this.planetId, e);
                    future.complete(PlanetUpgradeResult.FAILED_UNEXPECTED);
                }
            }

            planetData.setSizeUpgrade(planetData.getSizeUpgrade() + 1);
            future.complete(PlanetUpgradeResult.SUCCESS);
        }));

        // run the actions
        actionManager.runAction(
                new PlanetActionContext(initiator, this),
                upgrade.actionsForInitiator(),
                new HashMap<>()
        );
        this.getOnlineMembers(true).forEach(member -> {
            // FIXME this needs to be synced cross server
            final MLPPlayer mlpMember = INSTANCE.getPlayerManager().get(member.getUniqueId());
            actionManager.runAction(
                    new PlanetActionContext(mlpMember, this),
                    upgrade.actionsForMembers(),
                    new HashMap<>()
            );
        });

        return future;
    }

    public void upgradeMemberLimit(@NotNull MLPPlayer initiator) {
        final PlanetData planetData = this.getPlanetData();
        final PlanetConfig config = planetData.getPlanetConfig();
        final int nextUpgrade = planetData.getMemberLimitUpgrade() + 1;

        if (nextUpgrade > config.upgrades().memberLimitUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError(initiator, "Player tried to upgrade member limit but reached the maximum upgrade level.");
            return;
        }

        final PlanetMemberLimitUpgradeConfig memberConfig = memberConfig.upgrades().memberLimitUpgrades()
                .get(nextUpgrade);

        if (result == PlanetUpgradeResult.SUCCESS) {
            planetData.setMemberLimitUpgrade(nextUpgrade);
        }
    }
}
