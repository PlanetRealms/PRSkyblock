package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.quest.QuestSpec;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public final class RemotePlanetQuestRequirement extends RemotePlanetRequirement<Double> {
    private final QuestSpec spec;
    private String key = "";
    private PlanetRegionProgress.Period period = PlanetRegionProgress.Period.ONCE;

    public RemotePlanetQuestRequirement(String met, String notMet, List<String> actions, QuestSpec spec) {
        super(met, notMet, actions);
        this.spec = spec;
    }

    public void bind(String key, PlanetRegionProgress.Period period) {
        if (!this.key.isEmpty()) throw new IllegalArgumentException("Quest requirement cannot be shared between entries");
        this.key = key;
        this.period = period;
    }

    @Override
    public Double getCurrentValue(RemotePlanetRequirementContext context) {
        final var state = context.getRemotePlanetData().getQuestProgress().get(this.key);
        return state != null && state.getPeriod() == PlanetRegionProgress.currentPeriod(this.period) ? state.getValue() : 0d;
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) >= this.spec.amount();
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext context) {
        return (float) Math.clamp(this.getCurrentValue(context) / this.spec.amount(), 0, 1);
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext context) {
        return Long.toString(this.getCurrentValue(context).longValue());
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of("amount", Double.toString(this.spec.amount()));
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of();
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        throw new IllegalArgumentException("Tracked quests use explicit validated definitions");
    }
}
