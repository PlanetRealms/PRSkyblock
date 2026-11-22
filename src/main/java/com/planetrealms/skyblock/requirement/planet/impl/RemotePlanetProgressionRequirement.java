package com.planetrealms.skyblock.requirement.planet.impl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Set-based progression over existing planet records; no quest-specific handlers. */
@Getter
@NotNullByDefault
public final class RemotePlanetProgressionRequirement extends RemotePlanetRequirement<Integer> {
    public enum Source { UNLOCKED_REGIONS, REWARDED_REGIONS, COMPLETED_QUESTS }

    private final Source source;
    private final Set<String> ids;

    public RemotePlanetProgressionRequirement(String met, String notMet, List<String> actions, JsonObject json) {
        super(met, notMet, actions);
        final Set<String> allowed = Set.of("type", "source", "ids", "metDescription", "notMetDescription", "notMetActions");
        if (!allowed.containsAll(json.keySet())) throw new JsonParseException("Unsupported PROGRESSION option");
        this.source = Source.valueOf(json.get("source").getAsString());
        this.ids = json.getAsJsonArray("ids").asList().stream().map(element -> element.getAsString()).collect(Collectors.toUnmodifiableSet());
        if (this.ids.isEmpty() || this.ids.size() != json.getAsJsonArray("ids").size())
            throw new JsonParseException("PROGRESSION requires nonempty unique ids");
        if (this.source == Source.COMPLETED_QUESTS && this.ids.stream().anyMatch(id -> !id.matches("[a-z0-9_-]+:ONCE:[a-z][a-z0-9_.-]*")))
            throw new JsonParseException("COMPLETED_QUESTS references stable region:ONCE:entry IDs");
    }

    @Override
    public Integer getCurrentValue(RemotePlanetRequirementContext context) {
        final var data = context.getRemotePlanetData();
        return (int) this.ids.stream().filter(id -> switch (this.source) {
            case UNLOCKED_REGIONS -> data.getUnlockedRegions().contains(id);
            case REWARDED_REGIONS -> data.getRewardedRegions().contains(id);
            case COMPLETED_QUESTS -> data.getRegionChallenges().containsKey(id) && data.getRegionChallenges().get(id).isCompletedIn(0);
        }).count();
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context) == this.ids.size();
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext context) {
        return (float) this.getCurrentValue(context) / this.ids.size();
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext context) {
        return this.getCurrentValue(context).toString();
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of("amount", Integer.toString(this.ids.size()));
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of();
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        throw new IllegalArgumentException("Progression references use explicit definitions");
    }
}
