package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

/**
 * Region requirements GUI driven by guis/planet_region_unlock.json.
 * Individual regions still supply their own lockStatusItems in their configs.
 */
public final class PlanetRegionUnlockGUI extends ConfigChestGUI {
    private final PRPlayer player;
    private final UUID planetId;
    private final String regionId;
    private @Nullable StaticPane contentPane;
    private int page;

    public PlanetRegionUnlockGUI(@NotNull PRPlayer player, @NotNull UUID planetId,
                                 @NotNull String regionId) {
        super("planet_region_unlock");
        this.player = player;
        this.planetId = planetId;
        this.regionId = regionId;

        final var region = getPlanetData().getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown planet region: " + regionId);
        this.addResolver(Placeholder.component("region", region.displayName()));
        this.initialize();
    }

    private @NotNull RemotePlanetData getPlanetData() {
        return java.util.Objects.requireNonNull(
                PRSkyblock.INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false),
                "Planet data unavailable: " + planetId
        );
    }

    /**
     * Requirement slots are the free (0) cells in the GUI pattern that are
     * not reserved by the named status, unlock and navigation buttons.
     */
    private @NotNull List<Integer> requirementSlots() {
        final Set<Integer> reserved = new HashSet<>();
        for (final String name : List.of(
                "status", "previous_page", "next_page",
                "unlock_available", "unlock_locked", "unlock_complete")) {
            reserved.addAll(this.items.get(name).slots());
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

        final RemotePlanetData planetData = this.getPlanetData();
        final var regions = planetData.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = regions.getRegions().get(this.regionId);
        if (region == null) return;

        final List<Requirement> requirements = region.requirements().stream()
                .map(entry -> (Requirement) entry.requirement()).toList();
        final var context = new RemotePlanetRequirementContext(planetData);
        final TagResolver[] requirementResolvers = RequirementUtils
                .parseRequirementPlaceholders(requirements, context)
                .toArray(TagResolver[]::new);
        final TagResolver[] resolvers = Arrays.copyOf(requirementResolvers, requirementResolvers.length + 3);
        resolvers[requirementResolvers.length] = Placeholder.parsed("index",
                Integer.toString(planetData.getUnlockedRegions().size() + 1));
        resolvers[requirementResolvers.length + 1] =
                Placeholder.component("region", region.displayName());
        resolvers[requirementResolvers.length + 2] = Placeholder.parsed("progress",
                String.format(Locale.ROOT, "%.1f",
                        Math.clamp(RequirementUtils.getRequirementsProgress(requirements, context), 0, 1) * 100));

        final Set<String> unlocked = planetData.getUnlockedRegions();
        final PlanetRegionLockStatus status = unlocked.contains(regionId)
                ? PlanetRegionLockStatus.UNLOCKED
                : regions.canUnlock(unlocked, regionId)
                        ? PlanetRegionLockStatus.IN_PROGRESS : PlanetRegionLockStatus.LOCKED;

        // Region-specific status item; GUI config controls the location.
        final ConfigItemBuilder configuredStatus = region.lockStatusItems().get(status);
        final ConfigItemBuilder statusBuilder = configuredStatus != null
                ? configuredStatus : this.items.get("status").itemBuilder();
        for (final int slot : this.items.get("status").slots()) {
            this.contentPane.addItem(GuiButton.of(
                    statusBuilder.clone().addTagResolvers(resolvers).builder()), Slot.fromIndex(slot));
        }

        final List<Integer> slots = this.requirementSlots();
        if (!slots.isEmpty()) {
            final int pageCount = Math.max(1,
                    (region.requirements().size() + slots.size() - 1) / slots.size());
            this.page = Math.clamp(this.page, 0, pageCount - 1);
            final int first = this.page * slots.size();
            for (int index = first; index < Math.min(region.requirements().size(),
                    first + slots.size()); index++) {
                final ActionRequirement requirement = region.requirements().get(index).requirement();
                final boolean met = requirement.isMet(context);
                final float percent = Math.clamp(requirement.getProgress(context), 0, 1) * 100;
                final TagResolver[] entryResolvers = Arrays.copyOf(resolvers, resolvers.length + 4);
                entryResolvers[resolvers.length] = Placeholder.component("requirement",
                        ColorUtils.color("<requirement_" + (index + 1) + ">", requirementResolvers));
                entryResolvers[resolvers.length + 1] = Placeholder.parsed("requirement_index",
                        Integer.toString(index + 1));
                entryResolvers[resolvers.length + 2] = Placeholder.parsed("requirement_progress",
                        String.format(Locale.ROOT, "%.1f", percent));
                entryResolvers[resolvers.length + 3] = Placeholder.parsed("requirement_status",
                        met ? "<green>Completed" : "<red>Not completed");
                final String itemName = met ? "requirement_met" : "requirement_unmet";
                this.contentPane.addItem(GuiButton.of(this.items.get(itemName).itemBuilder()
                                .clone().addTagResolvers(entryResolvers).builder()),
                        Slot.fromIndex(slots.get(index - first)));
            }

            if (this.page > 0)
                this.setButton(this.contentPane, "previous_page", resolvers, event -> {
                    event.setCancelled(true);
                    this.page--;
                    this.updateDefaults();
                });
            if (this.page + 1 < pageCount)
                this.setButton(this.contentPane, "next_page", resolvers, event -> {
                    event.setCancelled(true);
                    this.page++;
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
                this.attemptUnlock(event.getWhoClicked(), region,
                        region.requirements().stream()
                                .map(PlanetRegionRequirement::requirement).toList());
        });

        this.addPane(Slot.fromIndex(0), this.contentPane);
    }

    private void attemptUnlock(@NotNull HumanEntity viewer, @NotNull PlanetRegionConfig region,
                               @NotNull List<ActionRequirement> requirements) {
        final RemotePlanetData planetData = this.getPlanetData();
        if (!planetData.getMembersUUIDs(true).contains(player.getPlayerId())) {
            viewer.sendMessage(ColorUtils.color("<red>Only planet members can unlock regions."));
            return;
        }
        if (!planetData.getPlanetConfig().regionsConfig()
                .canUnlock(planetData.getUnlockedRegions(), regionId)) {
            viewer.sendMessage(ColorUtils.color("<red>This region is no longer available."));
            return;
        }
        if (handleFailedRequirements(player, requirements, planetData))
            return;

        final var planet = PRSkyblock.INSTANCE.getPlanetManager().get(planetId);
        // FIXME: Support unlocking on a remote planet host via the normal remote action flow.
        if (planet == null) {
            viewer.sendMessage(ColorUtils.color("<red>Visit the planet to unlock this region."));
            return;
        }
        if (!planet.unlockRegion(regionId, false)) {
            viewer.sendMessage(ColorUtils.color("<red>The region could not be unlocked."));
            return;
        }
        // The unlock changed persistent planet ownership. Reward actions must
        // receive the post-unlock snapshot, not the pre-purchase view.
        PlanetUpgradesActions.runRegionUpgradeActions(
                player, RemotePlanetData.of(planet.getPlanetData()), region
        );
        new PlanetRegionUnlockGUI(player, planetId, regionId).show(viewer);
    }
}
