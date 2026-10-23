package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.player.region.ForwardPlanetRegionUnlockEvent;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.remote.listener.player.region.ForwardPlanetRegionUnlockListener.handleUnlock;
import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

/**
 * Region requirements GUI driven by guis/planet_region_unlock.json.
 * Common status-item styling is shared in this GUI's config.
 */
public final class PlanetRegionUnlockGUI extends ConfigChestGUI {

    private final PRPlayer player;
    private final UUID planetId;
    private final String regionId;
    private final @Nullable RemotePlanetData updatedPlanetData;
    private @Nullable StaticPane contentPane;
    private int page;
    private boolean unlocking;

    // Because we have the gui config for this in the gui folder and we just have the relative path here from the plugin root folder
    private static String guiName(UUID planetId, String regionId) {
        final RemotePlanetData data = getPlanetData(planetId);
        final PlanetRegionConfig region = data.getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown region: " + regionId);
        return region.guiConfig();
    }

    public PlanetRegionUnlockGUI(@NotNull PRPlayer player,
                                 @NotNull UUID planetId,
                                 @NotNull String regionId) {
        this(player, planetId, regionId, null);
    }

    private PlanetRegionUnlockGUI(@NotNull PRPlayer player,
                                  @NotNull UUID planetId,
                                  @NotNull String regionId,
                                  @Nullable RemotePlanetData updatedPlanetData) {
        super(guiName(planetId, regionId));
        this.player = player;
        this.planetId = planetId;
        this.regionId = regionId;
        this.updatedPlanetData = updatedPlanetData;

        final var region = getPlanetData(planetId).getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown planet region: " + regionId);
        this.addResolver(Placeholder.component("region", region.displayName()));
        this.initialize();
    }

    private static @NotNull RemotePlanetData getPlanetData(UUID planetId) {
        return Objects.requireNonNull(
                PRSkyblock.INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false),
                "Planet data unavailable: " + planetId
        );
    }

    /**
     * Requirement slots are the free (0) cells in the GUI pattern that are
     * not reserved by controls or explicitly positioned requirements.
     */
    private @NotNull List<Integer> requirementSlots() {
        final Set<Integer> reserved = new HashSet<>();
        for (final String name : List.of(
                "status_unlocked", "status_in_progress", "status_locked",
                "previous_page", "next_page",
                "unlock_available", "unlock_locked", "unlock_complete"
        )) {
            reserved.addAll(this.items.get(name).slots());
        }

        for (final var item : this.items.entrySet()) {
            if (item.getKey().matches("requirement_[0-9]+(_met|_unmet)?"))
                reserved.addAll(item.getValue().slots());
        }

        final List<Integer> slots = new ArrayList<>();
        for (int index = 0; index < this.getRows() * 9; index++) {
            if (this.mask.isEnabled(index % 9, index / 9) && !reserved.contains(index))
                slots.add(index);
        }
        return slots;
    }

    @Override
    protected void fill() {
        if (this.contentPane != null)
            this.getPanes().remove(this.contentPane);

        this.contentPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);

        final RemotePlanetData planetData = updatedPlanetData != null ? updatedPlanetData : getPlanetData(planetId);
        final var regions = planetData.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = regions.getRegions().get(this.regionId);
        if (region == null) return;

        final List<Requirement> requirements = region.requirements().stream()
                .map(entry -> (Requirement) entry.requirement())
                .toList();

        final var context = new RemotePlanetRequirementContext(planetData);
        final TagResolver[] requirementResolvers = RequirementUtils
                .parseRequirementPlaceholders(requirements, context)
                .toArray(TagResolver[]::new);

        final TagResolver[] resolvers = Arrays.copyOf(requirementResolvers, requirementResolvers.length + 3);

        resolvers[requirementResolvers.length] = Placeholder.parsed(
                "index",
                Integer.toString(planetData.getUnlockedRegions().size() + 1)
        );
        resolvers[requirementResolvers.length + 1] = Placeholder.component(
                "region",
                region.displayName()
        );
        resolvers[requirementResolvers.length + 2] = Placeholder.parsed(
                "progress",
                String.format(
                        Locale.ROOT,
                        "%.1f",
                        Math.clamp(RequirementUtils.getRequirementsProgress(requirements, context), 0, 1) * 100
                )
        );

        final Set<String> unlocked = planetData.getUnlockedRegions();
        final PlanetRegionLockStatus status = unlocked.contains(regionId)
                ? PlanetRegionLockStatus.UNLOCKED
                : regions.canUnlock(unlocked, regionId)
                ? PlanetRegionLockStatus.IN_PROGRESS : PlanetRegionLockStatus.LOCKED;

        final String statusItem = "status_" + status.name().toLowerCase(Locale.ROOT);
        final var statusBuilder = this.items.get(statusItem).itemBuilder();
        for (final int slot : this.items.get(statusItem).slots()) {
            this.contentPane.addItem(GuiButton.of(
                            statusBuilder
                                    .clone()
                                    .addTagResolvers(resolvers)
                                    .builder()
                    ),
                    Slot.fromIndex(slot)
            );
        }

        // Requirements with named item definitions are always drawn at their
        // configured slots. Only the remaining ones enter the auto-layout.
        final List<Integer> automatic = new ArrayList<>();
        for (int index = 0; index < region.requirements().size(); index++) {
            final boolean met = region.requirements().get(index).requirement().isMet(context);
            final String explicit = customRequirementItem(index, met);
            if (explicit == null) {
                automatic.add(index);
            } else {
                for (final int slot : this.items.get(explicit).slots())
                    this.drawRequirement(
                            region,
                            index,
                            explicit,
                            slot,
                            planetData,
                            context,
                            requirementResolvers,
                            resolvers
                    );
            }
        }

        final List<Integer> slots = this.requirementSlots();
        if (!slots.isEmpty()) {
            final int pageCount = Math.max(1, (automatic.size() + slots.size() - 1) / slots.size());
            this.page = Math.clamp(this.page, 0, pageCount - 1);
            final int first = this.page * slots.size();

            for (int position = first; position < Math.min(automatic.size(), first + slots.size()); position++) {
                final int index = automatic.get(position);
                final boolean met = region.requirements().get(index).requirement().isMet(context);
                this.drawRequirement(
                        region,
                        index,
                        met ? "requirement_met" : "requirement_unmet",
                        slots.get(position - first),
                        planetData,
                        context,
                        requirementResolvers,
                        resolvers
                );
            }

            if (page > 0)
                this.setButton(contentPane, "previous_page", resolvers, _ -> {
                    page--;
                    this.updateDefaults();
                });
            if (page + 1 < pageCount)
                this.setButton(contentPane, "next_page", resolvers, _ -> {
                    page++;
                    this.updateDefaults();
                });
        }

        final String unlockButton = switch (status) {
            case UNLOCKED -> "unlock_complete";
            case IN_PROGRESS -> "unlock_available";
            case LOCKED -> "unlock_locked";
        };

        this.setButton(this.contentPane, unlockButton, resolvers, event -> {
            event.setCancelled(true);
            if (status == PlanetRegionLockStatus.IN_PROGRESS)
                this.attemptUnlock(
                        event.getWhoClicked(),
                        region,
                        region.requirements().stream()
                                .map(PlanetRegionRequirement::requirement)
                                .toList()
                );
        });

        this.addPane(Slot.fromIndex(0), this.contentPane);
    }

    private @Nullable String customRequirementItem(int index, boolean met) {
        final String base = "requirement_" + (index + 1);
        final String specific = base + (met ? "_met" : "_unmet");

        if (this.items.containsKey(specific))
            return specific;
        if (this.items.containsKey(base))
            return base;

        final String other = base + (met ? "_unmet" : "_met");

        return this.items.containsKey(other)
                ? other
                : null;
    }

    private void drawRequirement(PlanetRegionConfig region,
                                 int index,
                                 String itemName,
                                 int slot,
                                 RemotePlanetData planetData,
                                 RemotePlanetRequirementContext context,
                                 TagResolver[] requirementResolvers,
                                 TagResolver[] commonResolvers
    ) {
        final ActionRequirement requirement = region.requirements().get(index).requirement();

        final boolean met = requirement.isMet(context);
        final float percent = Math.clamp(requirement.getProgress(context), 0, 1) * 100;

        final TagResolver[] tags = Arrays.copyOf(commonResolvers, commonResolvers.length + 6);
        final int start = commonResolvers.length;

        tags[start] = Placeholder.component(
                "requirement",
                ColorUtils.color("<requirement_" + (index + 1) + ">", requirementResolvers)
        );
        tags[start + 1] = Placeholder.parsed(
                "requirement_index",
                Integer.toString(index + 1)
        );
        tags[start + 2] = Placeholder.parsed(
                "requirement_progress",
                String.format(Locale.ROOT, "%.1f", percent)
        );
        tags[start + 3] = Placeholder.component(
                "requirement_status",
                ColorUtils.color(met ? "<green>Completed" : "<red>Not completed")
        );

        final String current, target;
        if (requirement instanceof RemotePlanetBankBalanceRequirement bank) {
            final var format = PRSkyblock.INSTANCE.getCompactNumberFormat();
            current = format.format(planetData.getBankBalance());
            target = format.format(bank.getBalance());
        } else {
            current = requirement.getCurrentValueString(context);
            target = "";
        }
        tags[start + 4] = Placeholder.parsed(
                "requirement_current",
                current
        );
        tags[start + 5] = Placeholder.parsed(
                "requirement_target",
                target
        );

        this.contentPane.addItem(GuiButton.of(
                        this.items.get(itemName)
                                .itemBuilder()
                                .clone()
                                .addTagResolvers(tags)
                                .builder()
                ),
                Slot.fromIndex(slot)
        );
    }

    private void attemptUnlock(@NotNull HumanEntity viewer,
                               @NotNull PlanetRegionConfig region,
                               @NotNull List<ActionRequirement> requirements
    ) {
        if (unlocking) return;

        final RemotePlanetData planetData = getPlanetData(planetId);
        if (!planetData.getPlanetConfig().regionsConfig()
                .canUnlock(planetData.getUnlockedRegions(), regionId)) {
            viewer.sendMessage(ColorUtils.color("<red>This region is no longer available."));
            return;
        }
        if (handleFailedRequirements(player, requirements, planetData))
            return;

        unlocking = true;
        final UUID viewerId = viewer.getUniqueId();
        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
            try {
                INSTANCE.getPlanetManager().runActionLocalOrRemoteSync(
                        planetId,
                        instance ->
                                this.finishUnlock(
                                        handleUnlock(instance, viewerId, regionId),
                                        viewerId,
                                        region
                                ),
                        (server, _) ->
                                this.finishUnlock(
                                        INSTANCE.getRemoteEventBus().postToServerAndWaitForResponse(
                                                new ForwardPlanetRegionUnlockEvent(planetId, viewerId, regionId),
                                                server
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
        }));
    }

    private void finishUnlock(@NotNull CompletableFuture<RemotePlanetData> future,
                              @NotNull UUID viewerId,
                              @NotNull PlanetRegionConfig region
    ) {
        future.whenComplete((data, error) -> {
            if (error != null)
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_UPGRADES,
                        "Failed to unlock region " + regionId + " for planet " + planetId,
                        error
                );

            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                unlocking = false;
                final Player viewer = Bukkit.getPlayer(viewerId);
                if (data == null || error != null) {
                    if (viewer != null)
                        viewer.sendMessage(ColorUtils.color("<red>The region could not be unlocked."));
                    return;
                }
                
                if (viewer != null)
                    // so he doesn't spam the unlock button while the actions are running
                    viewer.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                
                PlanetUpgradesActions.runRegionUnlockActions(player, data, region)
                        .thenRun(() -> {
                            if (viewer != null)
                                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                                        new PlanetRegionUnlockGUI(player, planetId, regionId, getPlanetData(planetId)).show(viewer)
                                ));
                        });
            }));
        });
    }
}
