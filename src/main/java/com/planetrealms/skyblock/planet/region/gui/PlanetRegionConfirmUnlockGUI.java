package com.planetrealms.skyblock.planet.region.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockRequirements;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockService;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.player.region.PlanetRegionUnlockRequest;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions;
import com.planetrealms.skyblock.planet.upgrade.gui.PlanetRegionUnlockGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * A small, separate confirmation for entering a locked region.
 * All costs are revalidated and charged on the authoritative planet server.
 */
@NotNullByDefault
public final class PlanetRegionConfirmUnlockGUI extends ConfigChestGUI {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final PlanetRegionUnlockService unlockService = INSTANCE.getPlanetRegionUnlockService();

    private final PRPlayer player;
    private final UUID planetId;
    private final String regionId;
    private @Nullable StaticPane contentPane;
    private boolean unlocking;

    public PlanetRegionConfirmUnlockGUI(PRPlayer player, UUID planetId, String regionId) {
        super("planet_region_confirm_unlock");
        this.player = player;
        this.planetId = planetId;
        this.regionId = regionId;

        final var region = this.getPlanetData().getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown planet region: " + regionId);
        this.addResolver(Placeholder.component("region", region.displayName()));
        this.initialize();
    }

    private RemotePlanetData getPlanetData() {
        return Objects.requireNonNull(
                INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(this.planetId, false),
                "Planet data unavailable: " + this.planetId
        );
    }

    @Override
    protected void fill() {
        if (this.contentPane != null)
            this.getPanes().remove(this.contentPane);

        this.contentPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);

        final RemotePlanetData data = this.getPlanetData();
        final var config = data.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = config.getRegions().get(this.regionId);
        if (region == null) return;

        final boolean adjacent = config.canUnlock(data.getUnlockedRegions(), regionId);
        final boolean affordable = PlanetRegionUnlockRequirements.areMet(region, data);
        final TagResolver[] tags = {
                Placeholder.component("region", region.displayName())
        };

        final boolean ready = affordable && adjacent;
        this.setButton(this.contentPane, ready ? "status_ready" : "status_blocked", tags,
                event -> event.setCancelled(true));

        // The GUI chooses where to display each requirement through its
        // requirement_1, requirement_2, ... item slots.
        final var requirements = region.unlockRequirements().stream()
                .map(entry -> (Requirement) entry.requirement())
                .toList();
        final TagResolver[] requirementTags = RequirementUtils.parseRequirementPlaceholders(
                requirements, new RemotePlanetRequirementContext(data)
        ).toArray(TagResolver[]::new);
        for (int index = 0; index < requirements.size(); index++) {
            final String item = "requirement_" + (index + 1);
            if (!this.items.containsKey(item))
                throw new IllegalStateException("Missing " + item + " in planet_region_confirm_unlock");
            this.setButton(this.contentPane, item, requirementTags, event -> event.setCancelled(true));
        }
        this.setButton(
                this.contentPane,
                ready ? "confirm" : "confirm_blocked",
                tags,
                event -> {
                    event.setCancelled(true);
                    if (affordable && adjacent)
                        this.attemptUnlock(event.getWhoClicked());
                }
        );
        this.setButton(
                this.contentPane,
                "cancel",
                tags,
                event -> {
                    event.setCancelled(true);
                    event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                }
        );
        this.addPane(Slot.fromIndex(0), this.contentPane);
    }

    private void attemptUnlock(HumanEntity viewer) {
        if (this.unlocking) return;
        final RemotePlanetData data = this.getPlanetData();
        final var config = data.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = config.getRegions().get(regionId);
        if (region == null || !config.canUnlock(data.getUnlockedRegions(), regionId)
                || !PlanetRegionUnlockRequirements.areMet(region, data)) {
            this.updateDefaults();
            return;
        }

        this.unlocking = true;
        final UUID viewerId = viewer.getUniqueId();
        INSTANCE.getTaskScheduler().schedule(Tasks.async(
                INSTANCE,
                _ -> {
                    try {
                        INSTANCE.getPlanetManager().runActionLocalOrRemoteSync(
                                planetId,
                                instance -> this.finishUnlock(
                                        unlockService.unlock(instance, viewerId, regionId),
                                        viewerId,
                                        region
                                ),
                                (server, _) -> this.finishUnlock(
                                        this.requestExecutor.forward(
                                                server,
                                                new PlanetRegionUnlockRequest(planetId, viewerId, regionId)
                                        ),
                                        viewerId,
                                        region
                                )
                        );
                    } catch (Exception exception) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_UPGRADES,
                                "Failed to route region unlock " + regionId + " for planet " + planetId,
                                exception
                        );
                        this.finishUnlock(CompletableFuture.completedFuture(null), viewerId, region);
                    }
                }
        ));
    }

    private void finishUnlock(
            CompletableFuture<RemotePlanetData> future,
            UUID viewerId,
            PlanetRegionConfig region
    ) {
        future.whenComplete((data, error) -> {
                    if (error != null)
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_UPGRADES,
                                "Failed to unlock region " + regionId + " for planet " + planetId,
                                error
                        );

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(
                            INSTANCE,
                            _ -> {
                                this.unlocking = false;
                                final Player viewer = Bukkit.getPlayer(viewerId);
                                if (data == null || error != null) {
                                    if (viewer != null) {
                                        viewer.sendMessage(ColorUtils.color(
                                                "<red>The region could not be unlocked. Check its unlock requirements."
                                        ));
                                        this.updateDefaults();
                                    }
                                    return;
                                }

                                if (viewer != null)
                                    viewer.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                                PlanetUpgradesActions.runRegionUnlockActions(this.player, data, region)
                                        .thenRun(() -> {
                                            if (viewer != null)
                                                INSTANCE.getTaskScheduler().schedule(Tasks.sync(
                                                        INSTANCE,
                                                        _ -> new PlanetRegionUnlockGUI(player, planetId, regionId, data)
                                                                .show(viewer)
                                                ));
                                        });
                            }
                    ));
                }
        );
    }
}
