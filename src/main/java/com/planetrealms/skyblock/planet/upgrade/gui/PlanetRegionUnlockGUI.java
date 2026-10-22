package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

/**
 * Dedicated region-level upgrade view: legacy status item styling and
 * requirement placeholders, with individual progress and paginated tasks.
 */
public final class PlanetRegionUnlockGUI extends ChestGui {
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = PRSkyblock.INSTANCE.getRemotePlanetManager();
    private static final int REQUIREMENTS_PER_PAGE = 36;

    private final PRPlayer player;
    private final UUID planetId;
    private final String regionId;
    private int page;

    public PlanetRegionUnlockGUI(@NotNull PRPlayer player,
                                 @NotNull UUID planetId,
                                 @NotNull String regionId) {
        super(
                6,
                ComponentHolder.of(
                        Component.text("Region: ", Style.style(NamedTextColor.YELLOW, TextDecoration.BOLD))
                                .append(displayName(planetId, regionId))
                )
        );
        this.player = player;
        this.planetId = planetId;
        this.regionId = regionId;
        this.setOnGlobalClick(event -> event.setCancelled(true));
        redraw();
    }

    private static RemotePlanetData getPlanetData(@NotNull UUID planetId) {
        return REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(planetId, false);
    }

    private static Component displayName(UUID planetId, String regionId) {
        final PlanetRegionConfig region = getPlanetData(planetId).getPlanetConfig().regionsConfig().getRegions().get(regionId);
        return region.displayName();
    }

    private void redraw() {
        final RemotePlanetData planetData = getPlanetData(planetId);
        final var regionConfig = planetData.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = regionConfig.getRegions().get(regionId);
        if (region == null) return;

        final var progressContext = new RemotePlanetRequirementContext(planetData);
        final List<Requirement> requirements = region.requirements().stream()
                .map(requirement -> (Requirement) requirement.requirement())
                .toList();
        final TagResolver[] resolvers = RequirementUtils
                .parseRequirementPlaceholders(requirements, progressContext)
                .toArray(TagResolver[]::new);
        final boolean unlocked = planetData.getUnlockedRegions().contains(regionId);
        final boolean reachable = regionConfig.canUnlock(planetData.getUnlockedRegions(), regionId);
        final PlanetRegionLockStatus status = unlocked
                ? PlanetRegionLockStatus.UNLOCKED
                : reachable ? PlanetRegionLockStatus.IN_PROGRESS : PlanetRegionLockStatus.LOCKED;

        this.getPanes().clear();
        final StaticPane pane = new StaticPane(9, 6, Pane.Priority.NORMAL);
        final float progress = Math.clamp(RequirementUtils.getRequirementsProgress(requirements, progressContext), 0, 1);
        final String percent = String.format(Locale.ROOT, "%.1f", progress * 100);

        final TagResolver[] statusResolvers = Arrays.copyOf(resolvers, resolvers.length + 2);
        statusResolvers[resolvers.length] = Placeholder.parsed("index",
                Integer.toString(planetData.getUnlockedRegions().size() + 1));
        statusResolvers[resolvers.length + 1] = Placeholder.component("region", region.displayName());
        final var custom = region.lockStatusItems().get(status);
        
        pane.addItem(GuiButton.of(
                        custom.clone()
                                .setTagResolvers(statusResolvers)
                                .builder()
                ),
                Slot.fromIndex(4)
        );

        final int first = page * REQUIREMENTS_PER_PAGE;
        for (int i = first; i < Math.min(region.requirements().size(),
                first + REQUIREMENTS_PER_PAGE); i++) {
            final var requirement = region.requirements().get(i).requirement();
            final boolean met = requirement.isMet(progressContext);
            final float fraction = Math.clamp(requirement.getProgress(progressContext), 0, 1);
            final int position = 9 + i - first;
            pane.addItem(GuiButton.of(new ItemBuilder(met ? Material.LIME_DYE : Material.RED_DYE)
                            .displayName(ColorUtils.color("<requirement_" + (i + 1) + ">", resolvers))
                            .lore(ColorUtils.color(List.of(
                                    "<gray>Progress: <yellow>" + String.format(
                                            Locale.ROOT, "%.1f", 100 * fraction) + "%",
                                    met ? "<green>Completed" : "<red>Not completed"
                            )))),
                    Slot.fromIndex(position));
        }

        if (page > 0) {
            pane.addItem(GuiButton.of(new ItemBuilder(Material.ARROW)
                    .displayName(ColorUtils.color("<yellow>Previous page")), event -> {
                event.setCancelled(true);
                page--;
                redraw();
                update();
            }), Slot.fromIndex(45));
        }
        if (first + REQUIREMENTS_PER_PAGE < region.requirements().size()) {
            pane.addItem(GuiButton.of(new ItemBuilder(Material.ARROW)
                    .displayName(ColorUtils.color("<yellow>Next page")), event -> {
                event.setCancelled(true);
                page++;
                redraw();
                update();
            }), Slot.fromIndex(53));
        }

        final boolean canPurchase = !unlocked && reachable;
        pane.addItem(GuiButton.of(new ItemBuilder(
                        unlocked ? Material.LIME_CONCRETE : canPurchase ? Material.EMERALD : Material.BARRIER)
                        .displayName(ColorUtils.color(unlocked ? "<green>Region unlocked"
                                : canPurchase ? "<green><bold>Unlock region" : "<red>Region locked"))
                        .lore(ColorUtils.color(canPurchase
                                ? List.of("<gray>Complete every requirement to unlock.", "<yellow>Click to unlock!")
                                : List.of("<gray>Requires a connected unlocked region.")
                        )),
                event -> {
                    event.setCancelled(true);
                    if (canPurchase)
                        this.attemptUnlock(
                                event.getWhoClicked(),
                                region,
                                region.requirements().stream()
                                        .map(PlanetRegionRequirement::requirement)
                                        .toList()
                        );
                }), Slot.fromIndex(49));

        this.addPane(Slot.fromIndex(0), pane);
    }

    private void attemptUnlock(HumanEntity viewer, PlanetRegionConfig region, List<ActionRequirement> requirements) {
        final RemotePlanetData planetData = getPlanetData(planetId);
        if (!planetData.getPlanetConfig().regionsConfig().canUnlock(planetData.getUnlockedRegions(), regionId)) {
            viewer.sendMessage(ColorUtils.color("<red>This region is no longer available."));
            return;
        }

        if (handleFailedRequirements(player, requirements, planetData))
            return;

        final var planet = PRSkyblock.INSTANCE.getPlanetManager().get(planetId);
        // FIXME add remote event for this!!
        if (planet == null) {
            viewer.sendMessage(ColorUtils.color("<red>Visit the planet to unlock this region."));
            return;
        }

        if (!planet.unlockRegion(regionId, false)) {
            viewer.sendMessage(ColorUtils.color("<red>The region could not be unlocked."));
            return;
        }
        PlanetUpgradesActions.runRegionUpgradeActions(player, planetData, region);

        new PlanetRegionUnlockGUI(player, planetId, regionId).show(viewer);
    }
}
