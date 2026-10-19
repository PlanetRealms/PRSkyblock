package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegion;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeStatus;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

/**
 * Dedicated region-level upgrade view: legacy status item styling and
 * requirement placeholders, with individual progress and paginated tasks.
 */
public final class PlanetRegionUnlockGUI extends ChestGui {
    private static final int REQUIREMENTS_PER_PAGE = 36;

    private final PRPlayer player;
    private final RemotePlanetData initialData;
    private final @Nullable PlanetInstance planet;
    private final String regionId;
    private int page;

    public PlanetRegionUnlockGUI(@NotNull PRPlayer player, @NotNull RemotePlanetData data,
                                 @Nullable PlanetInstance planet, @NotNull String regionId) {
        super(6, ComponentHolder.of(ColorUtils.color("<gold><bold>Region: <yellow>"
                + displayName(data, regionId))));
        this.player = player;
        this.initialData = data;
        this.planet = planet;
        this.regionId = regionId;
        this.setOnGlobalClick(event -> event.setCancelled(true));
        redraw();
    }

    private static String displayName(RemotePlanetData data, String id) {
        final PlanetRegion region = data.getPlanetConfig().regions().regions().get(id);
        return region == null || region.levelUpgrade() == null ? id : region.levelUpgrade().name();
    }

    private RemotePlanetData snapshot() {
        return planet != null ? RemotePlanetData.of(planet.getPlanetData()) : initialData;
    }

    private void redraw() {
        final RemotePlanetData data = snapshot();
        final var regionConfig = data.getPlanetConfig().regions();
        final PlanetRegion region = regionConfig.regions().get(regionId);
        if (region == null) return;

        final var progressContext = new RemotePlanetRequirementContext(data);
        final List<Requirement> requirements = region.requirements().stream()
                .map(r -> (Requirement) r).toList();
        final TagResolver[] resolvers = RequirementUtils
                .parseRequirementPlaceholders(requirements, progressContext)
                .toArray(TagResolver[]::new);
        final boolean unlocked = data.getUnlockedRegions().contains(regionId);
        final boolean reachable = regionConfig.canUnlock(data.getUnlockedRegions(), regionId);
        final PlanetLevelUpgradeStatus status = unlocked
                ? PlanetLevelUpgradeStatus.UNLOCKED
                : reachable ? PlanetLevelUpgradeStatus.IN_PROGRESS : PlanetLevelUpgradeStatus.LOCKED;
        final Material statusMaterial = switch (status) {
            case UNLOCKED -> Material.LIME_STAINED_GLASS_PANE;
            case IN_PROGRESS -> Material.YELLOW_STAINED_GLASS_PANE;
            case LOCKED -> Material.RED_STAINED_GLASS_PANE;
        };
        final String color = switch (status) {
            case UNLOCKED -> "<green>";
            case IN_PROGRESS -> "<yellow>";
            case LOCKED -> "<red>";
        };

        this.getPanes().clear();
        final StaticPane pane = new StaticPane(9, 6, Pane.Priority.NORMAL);
        final float progress = Math.max(0, Math.min(1,
                RequirementUtils.getRequirementsProgress(requirements, progressContext)));
        final String percent = String.format(java.util.Locale.ROOT, "%.1f", progress * 100);

        final TagResolver[] statusResolvers = java.util.Arrays.copyOf(resolvers, resolvers.length + 2);
        statusResolvers[resolvers.length] = Placeholder.parsed("index",
                Integer.toString(data.getUnlockedRegions().size() + 1));
        statusResolvers[resolvers.length + 1] = Placeholder.parsed("region", displayName(data, regionId));
        final var custom = region.levelUpgrade() == null ? null
                : region.levelUpgrade().statusItems().get(status);
        if (custom != null) {
            pane.addItem(GuiButton.of(custom.clone().setTagResolvers(statusResolvers).builder()),
                    Slot.fromIndex(4));
        } else {
            pane.addItem(GuiButton.of(new ItemBuilder(statusMaterial)
                            .displayName(ColorUtils.color(color + "<bold>" + displayName(data, regionId)))
                            .lore(ColorUtils.color(List.of(
                                    "<gray>Status: " + color + status.name().replace('_', ' '),
                                    "<gray>Overall progress: <yellow>" + percent + "%",
                                    "<gray>Completed requirements: <white>"
                                            + region.requirements().stream().filter(r ->
                                            r.isMet(progressContext)).count()
                                            + "<gray>/" + region.requirements().size()
                            )))),
                    Slot.fromIndex(4));
        }

        final int first = page * REQUIREMENTS_PER_PAGE;
        for (int i = first; i < Math.min(region.requirements().size(),
                first + REQUIREMENTS_PER_PAGE); i++) {
            final var requirement = region.requirements().get(i);
            final boolean met = requirement.isMet(progressContext);
            final float fraction = Math.max(0, Math.min(1, requirement.getProgress(progressContext)));
            final int position = 9 + i - first;
            pane.addItem(GuiButton.of(new ItemBuilder(met ? Material.LIME_DYE : Material.RED_DYE)
                            .displayName(ColorUtils.color("<requirement_" + (i + 1) + ">", resolvers))
                            .lore(ColorUtils.color(List.of(
                                    "<gray>Progress: <yellow>" + String.format(
                                            java.util.Locale.ROOT, "%.1f", 100 * fraction) + "%",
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
                                ? List.of("<gray>Complete every requirement to unlock.",
                                planet == null ? "<gray>Visit the planet border to unlock."
                                        : "<yellow>Click to unlock!")
                                : List.of("<gray>Requires a connected unlocked region."))),
                event -> {
                    event.setCancelled(true);
                    if (canPurchase) attemptUnlock();
                }), Slot.fromIndex(49));

        this.addPane(Slot.fromIndex(0), pane);
    }

    private void attemptUnlock() {
        final Player viewer = Bukkit.getPlayer(player.getPlayerId());
        if (viewer == null) return;
        if (planet == null) {
            viewer.sendMessage(ColorUtils.color("<red>Visit this region's border to unlock it."));
            return;
        }

        // Only owner/members can mutate island progression.
        final var data = planet.getPlanetData();
        if (!data.getMembersUUIDs(true).contains(player.getPlayerId())) {
            viewer.sendMessage(ColorUtils.color("<red>Only planet members may unlock regions."));
            return;
        }
        final PlanetRegion region = data.getPlanetConfig().regions().regions().get(regionId);
        if (region == null || !data.getPlanetConfig().regions()
                .canUnlock(data.getUnlockedRegions(), regionId)) {
            viewer.sendMessage(ColorUtils.color("<red>This region is no longer available."));
            return;
        }
        if (handleFailedRequirements(player, region.requirements(), RemotePlanetData.of(data)))
            return;
        if (!planet.unlockRegion(regionId, false)) {
            viewer.sendMessage(ColorUtils.color("<red>The region could not be unlocked."));
            return;
        }
        final RemotePlanetData updated = RemotePlanetData.of(planet.getPlanetData());
        if (region.levelUpgrade() != null)
            PlanetUpgradesActions.runRegionUpgradeActions(player, updated, region.levelUpgrade());

        viewer.sendMessage(ColorUtils.color("<green>Unlocked region <yellow>"
                + displayName(updated, regionId) + "<green>!"));
        new PlanetRegionUnlockGUI(player, updated, planet, regionId).show(viewer);
    }
}
