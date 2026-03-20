package gg.mylittleplanet.skyblock.season.info;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.google.gson.*;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;

import java.lang.reflect.Type;
import java.util.*;

@MLPJsonAdapter(SeasonInfo.class)
public class SeasonInfoAdapter implements JsonDeserializer<SeasonInfo> {

    @Override
    public SeasonInfo deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int seasonNumber = jsonObject.get("season").getAsInt();

        final Table<PlanetSkillType, String, Float> amplifiedSkills = HashBasedTable.create();
        final JsonArray infoArray = jsonObject.getAsJsonArray("amplifiers");
        if (infoArray != null) {
            for (JsonElement infoElement : infoArray) {
                final JsonObject infoEntry = infoElement.getAsJsonObject();

                final PlanetSkillType skillType = PlanetSkillType.valueOf(infoEntry.get("skill").getAsString());
                final float multiplier = infoEntry.get("multiplier").getAsFloat();

                for (JsonElement jsonElement : infoEntry.getAsJsonArray("subtypes").asList()) {
                    final String subtype = jsonElement.getAsString();

                    amplifiedSkills.put(skillType, subtype, multiplier);
                }
            }
        }
        final int maxAmplifiedPointsPerDay = jsonObject.get("maxAmplifiedPointsPerDay").getAsInt();

        return new SeasonInfo(seasonNumber, amplifiedSkills, maxAmplifiedPointsPerDay);
    }
}
