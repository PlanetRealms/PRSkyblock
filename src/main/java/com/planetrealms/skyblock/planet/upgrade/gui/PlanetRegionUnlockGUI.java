package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.toolkit.gui.button.GuiButton;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Region progression objectives GUI. Unlock confirmation has a separate
 * compact interface and never shares this detail layout.
 */
@NotNullByDefault
public final class PlanetRegionUnlockGUI extends ConfigChestGUI {
    private final PRPlayer player;
    private final UUID planetId;
    private final String regionId;
    private final PlanetRegionProgress.Period period;
    private final @Nullable RemotePlanetData updatedPlanetData;
    private @Nullable StaticPane contentPane;
    private int page;

    // Because we have the gui config for this in the gui folder and we just have the relative path here from the plugin root folder
    private static String guiName(UUID planetId, String regionId, PlanetRegionProgress.Period period) {
        final RemotePlanetData data = getPlanetData(planetId);
        final PlanetRegionConfig region = data.getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown region: " + regionId);
        final String base = region.guiConfig();
        if (period == PlanetRegionProgress.Period.ONCE)
            return base;
        final String periodSuffix = period.name().toLowerCase(Locale.ROOT);
        final String specific = base + "_" + periodSuffix;
        if (PRSkyblock.INSTANCE.getGUIConfigManager().get(specific) != null)
            return specific;
        final String fallback = "planet_region_" + periodSuffix;
        if (PRSkyblock.INSTANCE.getGUIConfigManager().get(fallback) != null)
            return fallback;
        return base;
    }

    public PlanetRegionUnlockGUI(
            PRPlayer player,
            UUID planetId,
            String regionId
    ) {
        this(player, planetId, regionId, PlanetRegionProgress.Period.ONCE, null);
    }

    public PlanetRegionUnlockGUI(
            PRPlayer player,
            UUID planetId,
            String regionId,
            @Nullable RemotePlanetData updatedPlanetData
    ) {
        this(player, planetId, regionId, PlanetRegionProgress.Period.ONCE, updatedPlanetData);
    }

    public PlanetRegionUnlockGUI(
            PRPlayer player,
            UUID planetId,
            String regionId,
            PlanetRegionProgress.Period period
    ) {
        this(player, planetId, regionId, period, null);
    }

    public PlanetRegionUnlockGUI(
            PRPlayer player,
            UUID planetId,
            String regionId,
            PlanetRegionProgress.Period period,
            @Nullable RemotePlanetData updatedPlanetData
    ) {
        super(guiName(planetId, regionId, period));
        this.player = player;
        this.planetId = planetId;
        this.regionId = regionId;
        this.period = period;
        this.updatedPlanetData = updatedPlanetData;

        final RemotePlanetData planetData = updatedPlanetData != null ? updatedPlanetData : getPlanetData(planetId);
        final var region = planetData.getPlanetConfig().regionsConfig().getRegions().get(regionId);
        if (region == null)
            throw new IllegalArgumentException("Unknown planet region: " + regionId);
        this.addResolver(Placeholder.component("region", region.displayName()));
        this.addResolver(Placeholder.unparsed("region_id", regionId));
        this.addResolver(Placeholder.parsed("main_progress", progressByPeriod(region, planetData, PlanetRegionProgress.Period.ONCE)));
        this.addResolver(Placeholder.parsed("daily_progress", progressByPeriod(region, planetData, PlanetRegionProgress.Period.DAILY)));
        this.addResolver(Placeholder.parsed("weekly_progress", progressByPeriod(region, planetData, PlanetRegionProgress.Period.WEEKLY)));
        this.addResolver(Placeholder.parsed("active_period", switch (period) {
            case ONCE -> "Main";
            case DAILY -> "Daily";
            case WEEKLY -> "Weekly";
        }));
        this.updateTitle();
        this.initialize();
    }

    private static RemotePlanetData getPlanetData(UUID planetId) {
        return Objects.requireNonNull(
                PRSkyblock.INSTANCE.getRemotePlanetManager().getPlanetDataByPlanetId(planetId, false),
                "Planet data unavailable: " + planetId
        );
    }

    /**
     * Requirement slots are the free (0) cells in the GUI pattern that are
     * not reserved by controls or explicitly positioned requirements.
     */
    private List<Integer> requirementSlots() {
        final Set<Integer> reserved = new HashSet<>();
        for (final String name : List.of(
                "status_unlocked",
                "status_main_complete",
                "status_complete",
                "status_available",
                "status_locked",
                "previous_page",
                "next_page",
                "unlock_locked",
                "unlock_complete",
                "unlock_progress",
                "tab_main",
                "tab_daily",
                "tab_weekly",
                "empty_challenges"
        )) {
            final var configItem = this.items.get(name);
            if (configItem != null)
                reserved.addAll(configItem.slots());
        }

        for (final var item : this.items.entrySet()) {
            if (item.getKey().matches("(main_|daily_|weekly_)?requirement_[0-9]+(_met|_unmet)?"))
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

        final Set<String> unlocked = planetData.getUnlockedRegions();
        final PlanetRegionLockStatus status = unlocked.contains(regionId)
                ? PlanetRegionLockStatus.UNLOCKED
                : regions.canUnlock(unlocked, regionId)
                        ? PlanetRegionLockStatus.AVAILABLE
                        : PlanetRegionLockStatus.LOCKED;

        final List<PlanetRegionProgress.Entry> allEntries = PlanetRegionProgress.entries(region);
        final List<PlanetRegionProgress.Entry> entries = allEntries.stream()
                .filter(entry -> entry.period() == this.period)
                .toList();
        @SuppressWarnings("rawtypes")
        final List<Requirement> requirements = entries.stream()
                .map(entry -> (Requirement) entry.requirement().requirement())
                .toList();

        final var context = new RemotePlanetRequirementContext(planetData);
        final TagResolver[] requirementResolvers = RequirementUtils
                .parseRequirementPlaceholders(requirements, context)
                .toArray(TagResolver[]::new);

        final TagResolver[] resolvers = Arrays.copyOf(requirementResolvers, requirementResolvers.length + 8);
        resolvers[requirementResolvers.length] = Placeholder.parsed(
                "index",
                Integer.toString(unlocked.size() + 1)
        );
        resolvers[requirementResolvers.length + 1] = Placeholder.component(
                "region",
                region.displayName()
        );
        resolvers[requirementResolvers.length + 2] = Placeholder.parsed(
                "progress",
                RequirementUtils.formatProgressPercentage(
                        status == PlanetRegionLockStatus.UNLOCKED
                                ? PlanetRegionProgress.totalProgress(region, planetData)
                                : 0f
                )
        );
        resolvers[requirementResolvers.length + 3] = Placeholder.parsed(
                "unlock_points",
                Integer.toString(planetData.getRegionUnlockPoints())
        );
        resolvers[requirementResolvers.length + 4] = Placeholder.parsed(
                "main_progress",
                progressByPeriod(region, planetData, PlanetRegionProgress.Period.ONCE)
        );
        resolvers[requirementResolvers.length + 5] = Placeholder.parsed(
                "daily_progress",
                progressByPeriod(region, planetData, PlanetRegionProgress.Period.DAILY)
        );
        resolvers[requirementResolvers.length + 6] = Placeholder.parsed(
                "weekly_progress",
                progressByPeriod(region, planetData, PlanetRegionProgress.Period.WEEKLY)
        );
        resolvers[requirementResolvers.length + 7] = Placeholder.parsed(
                "active_period",
                switch (this.period) {
                    case ONCE -> "Main";
                    case DAILY -> "Daily";
                    case WEEKLY -> "Weekly";
                }
        );

        final String statusItem = switch (status) {
            case UNLOCKED -> switch (PlanetRegionProgress.completionStatus(region, planetData)) {
                case IN_PROGRESS -> "status_unlocked";
                case MAIN_COMPLETE -> "status_main_complete";
                case COMPLETE -> "status_complete";
            };
            case AVAILABLE -> "status_available";
            case LOCKED -> "status_locked";
        };
        final var statusBuilder = this.items.get(statusItem).itemBuilder();
        for (final int slot : this.items.get(statusItem).slots())
            this.contentPane.addItem(
                    GuiButton.of(statusBuilder.clone().addTagResolvers(resolvers).builder()),
                    Slot.fromIndex(slot)
            );

        // Locked regions never show their requirements. Once unlocked, their
        // permanent and calendar challenges become the active progression.
        if (status == PlanetRegionLockStatus.UNLOCKED) {
            if (entries.isEmpty() && this.items.containsKey("empty_challenges")) {
                final var emptyItem = this.items.get("empty_challenges");
                for (final int slot : emptyItem.slots()) {
                    this.contentPane.addItem(
                            GuiButton.of(
                                    emptyItem.itemBuilder().clone().addTagResolvers(resolvers).builder(),
                                    event -> event.setCancelled(true)
                            ),
                            Slot.fromIndex(slot)
                    );
                }
            }

            final List<Integer> automatic = new ArrayList<>();
            for (int index = 0; index < entries.size(); index++) {
                final var entry = entries.get(index);
                final boolean met = PlanetRegionProgress.isMet(regionId, entry, planetData, context);
                final String explicit = customRequirementItem(entry, met);
                if (explicit == null) {
                    automatic.add(index);
                } else {
                    for (final int slot : this.items.get(explicit).slots())
                        this.drawRequirement(
                                entry,
                                index,
                                explicit,
                                slot,
                                planetData,
                                context,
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
                    final var entry = entries.get(index);
                    final boolean met = PlanetRegionProgress.isMet(regionId, entry, planetData, context);
                    this.drawRequirement(
                            entry,
                            index,
                            met ? "requirement_met" : "requirement_unmet",
                            slots.get(position - first),
                            planetData,
                            context,
                            resolvers
                    );
                }

                if (page > 0)
                    this.setButton(
                            contentPane,
                            "previous_page",
                            resolvers,
                            _ -> {
                                page--;
                                this.updateDefaults();
                            }
                    );
                if (page + 1 < pageCount)
                    this.setButton(
                            contentPane,
                            "next_page",
                            resolvers,
                            _ -> {
                                page++;
                                this.updateDefaults();
                            }
                    );
            }
        }

        final String progressButton = status == PlanetRegionLockStatus.UNLOCKED
                ? planetData.getRewardedRegions().contains(regionId)
                        ? "unlock_complete"
                        : "unlock_progress"
                : "unlock_locked";
        this.setButton(this.contentPane, progressButton, resolvers, event -> event.setCancelled(true));

        this.addPane(Slot.fromIndex(0), this.contentPane);
    }

    private static String progressByPeriod(
            PlanetRegionConfig region,
            RemotePlanetData data,
            PlanetRegionProgress.Period period
    ) {
        final int count = switch (period) {
            case ONCE -> region.requirements().size();
            case DAILY -> region.dailyChallenges().size();
            case WEEKLY -> region.weeklyChallenges().size();
        };
        return count == 0
                ? "None"
                : RequirementUtils.formatProgressPercentage(
                        PlanetRegionProgress.periodProgress(region, data, period)
                ) + "%";
    }

    private @Nullable String customRequirementItem(PlanetRegionProgress.Entry entry, boolean met) {
        final String periodPrefix = entry.period().name().toLowerCase(Locale.ROOT) + "_requirement_";
        final String reqPrefix = "requirement_";
        for (final String prefix : List.of(periodPrefix, reqPrefix)) {
            final String base = prefix + (entry.index() + 1);
            final String specific = base + (met ? "_met" : "_unmet");

            if (this.items.containsKey(specific))
                return specific;
            if (this.items.containsKey(base))
                return base;

            final String other = base + (met ? "_unmet" : "_met");

            if (this.items.containsKey(other))
                return other;
        }

        return null;
    }

    private void drawRequirement(
            PlanetRegionProgress.Entry entry,
            int index,
            String itemName,
            int slot,
            RemotePlanetData planetData,
            RemotePlanetRequirementContext context,
            TagResolver[] commonResolvers
    ) {
        @SuppressWarnings("unchecked")
        final ActionRequirement<RemotePlanetRequirementContext, ?> requirement =
                (ActionRequirement<RemotePlanetRequirementContext, ?>) entry.requirement().requirement();
        final boolean met = PlanetRegionProgress.isMet(regionId, entry, planetData, context);
        final float progress = PlanetRegionProgress.progress(regionId, entry, planetData, context);
        final String percentage = RequirementUtils.formatProgressPercentage(progress);

        final String current, target;
        if (PlanetRegionProgress.isIncremental(entry)) {
            final long targetAmount = (long) PlanetRegionProgress.targetValue(entry);
            final long earned = (long) PlanetRegionProgress.earnedInPeriod(
                    regionId,
                    entry,
                    planetData,
                    context
            );
            // Persisted challenge completions still display as complete after
            // a rollover or once this region has already awarded its point.
            current = Long.toString(met ? targetAmount : Math.min(earned, targetAmount));
            target = Long.toString(targetAmount);
        } else if (requirement instanceof RemotePlanetBankBalanceRequirement bank) {
            final var format = PRSkyblock.INSTANCE.getCompactNumberFormat();
            current = format.format(planetData.getBankBalance());
            target = format.format(bank.getBalance());
        } else {
            current = requirement.getCurrentValueString(context);
            final double targetValue = PlanetRegionProgress.targetValue(entry);
            target = targetValue > 0 ? Long.toString((long) targetValue) : "";
        }

        final TagResolver[] tags = Arrays.copyOf(commonResolvers, commonResolvers.length + 8);
        final int start = commonResolvers.length;
        final List<TagResolver> descriptionResolvers = new ArrayList<>();
        descriptionResolvers.add(Placeholder.parsed("requirement_amount", current));
        final Map<String, String> placeholders = requirement.getPlaceholders();
        placeholders.forEach((key, value) ->
                descriptionResolvers.add(Placeholder.parsed(key, value))
        );

        tags[start] = Placeholder.component(
                "requirement",
                ColorUtils.color(
                        met ? requirement.getMetDescription() : requirement.getNotMetDescription(),
                        descriptionResolvers.toArray(TagResolver[]::new)
                )
        );
        tags[start + 1] = Placeholder.parsed("requirement_index", Integer.toString(entry.index() + 1));
        tags[start + 2] = Placeholder.parsed("requirement_progress", percentage);
        tags[start + 3] = Placeholder.component(
                "requirement_status",
                ColorUtils.color(met ? "<green>Completed" : "<red>Not completed")
        );
        tags[start + 4] = Placeholder.parsed("requirement_current", current);
        tags[start + 5] = Placeholder.parsed("requirement_target", target);
        tags[start + 6] = Placeholder.parsed(
                "requirement_period",
                switch (entry.period()) {
                    case ONCE -> "Main";
                    case DAILY -> "Daily";
                    case WEEKLY -> "Weekly";
                }
        );
        tags[start + 7] = Placeholder.parsed(
                "requirement_progress_text",
                target.isBlank() ? percentage + "%" : current + " / " + target + " (" + percentage + "%)"
        );

        this.contentPane.addItem(
                GuiButton.of(
                        this.items.get(itemName)
                                .itemBuilder()
                                .clone()
                                .addTagResolvers(tags)
                                .builder(),
                        event -> event.setCancelled(true)
                ),
                Slot.fromIndex(slot)
        );
    }

    @Override
    protected Map<String, String> getActionPlaceholders() {
        return Map.of(
                "<region>", this.regionId,
                "<region_id>", this.regionId,
                "<period>", switch (this.period) {
                    case ONCE -> "main";
                    case DAILY -> "daily";
                    case WEEKLY -> "weekly";
                }
        );
    }
}
