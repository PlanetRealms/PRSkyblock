package com.planetrealms.skyblock.requirement;

import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.planet.region.quest.QuestSpec;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetQuestRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetProgressionRequirement;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.requirement.defaults.impl.ConstantRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement.DataType;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillSubTypePointsRequirement;
import com.planetrealms.skyblock.requirement.player.impl.PlayerEconomyRequirement;
import com.planetrealms.skyblock.requirement.player.impl.PlayerPermissionRequirement;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRJsonAdapter(value = Requirement.class, hierarchy = true)
@NotNullByDefault
public class RequirementAdapter implements JsonSerializer<Requirement<?>>, JsonDeserializer<Requirement<?>> {

    @Override
    public JsonElement serialize(Requirement<?> src, Type typeOfSrc, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("metDescription", src.getMetDescription());
        jsonObject.addProperty("notMetDescription", src.getNotMetDescription());
        if (src instanceof ActionRequirement<?, ?> actionRequirement) {
            jsonObject.add("notMetActions", ctx.serialize(actionRequirement.getNotMetActions()));
        }

        if (src instanceof RemotePlanetProgressionRequirement progression) {
            jsonObject.addProperty("type", "PROGRESSION");
            jsonObject.addProperty("source", progression.getSource().name());
            jsonObject.add("ids", ctx.serialize(progression.getIds()));
        } else if (src instanceof RemotePlanetQuestRequirement quest) {
            quest.getSpec().json().entrySet().forEach(entry -> jsonObject.add(entry.getKey(), entry.getValue().deepCopy()));
        } else if (src instanceof ConstantRequirement constantRequirement) {
            jsonObject.addProperty("type", "CONSTANT");
            jsonObject.addProperty("result", constantRequirement.isResult());
        } else if (src instanceof RemotePlanetPointsRequirement planetPointsRequirement) {
            jsonObject.addProperty("type", "PLANET_POINTS");
            jsonObject.addProperty("amount", planetPointsRequirement.getAmount());
        } else if (src instanceof RemotePlanetSkillPointsRequirement planetSkillPointsRequirement) {
            jsonObject.addProperty("type", "PLANET_SKILL_POINTS");
            jsonObject.addProperty("source", planetSkillPointsRequirement.getSource().name());
            jsonObject.addProperty("amount", planetSkillPointsRequirement.getAmount());
            jsonObject.addProperty("dataType", planetSkillPointsRequirement.getDataType().name());
        } else if (src instanceof RemotePlanetSkillSubTypePointsRequirement planetPointsRequirement) {
            jsonObject.addProperty("type", "PLANET_SKILL_SUBTYPE_POINTS");
            jsonObject.addProperty("source", planetPointsRequirement.getSource().name());
            jsonObject.addProperty("amount", planetPointsRequirement.getAmount());
            jsonObject.addProperty("dataType", planetPointsRequirement.getDataType().name());
            jsonObject.add("subTypes", ctx.serialize(planetPointsRequirement.getSubTypes(), String[].class));
        } else if (src instanceof PlayerEconomyRequirement playerEconomyRequirement) {
            jsonObject.addProperty("type", "PLAYER_ECONOMY");
            jsonObject.addProperty("economyType", playerEconomyRequirement.getEconomyType().name());
            jsonObject.addProperty("amount", playerEconomyRequirement.getAmount());
        } else if (src instanceof PlayerPermissionRequirement playerPermissionRequirement) {
            jsonObject.addProperty("type", "PLAYER_PERMISSION");
            jsonObject.addProperty("permission", playerPermissionRequirement.getPermission());
            jsonObject.addProperty("status", playerPermissionRequirement.isStatus());
        } else if (src instanceof RemotePlanetBankBalanceRequirement bankBalanceRequirement) {
            jsonObject.addProperty("type", "PLANET_BANK_BALANCE");
            jsonObject.addProperty("balance", bankBalanceRequirement.getBalance());
        } else if (src instanceof RemotePlanetRegionUnlockPointsRequirement unlockPoints) {
            jsonObject.addProperty("type", "REGION_UNLOCK_POINTS");
            jsonObject.addProperty("amount", unlockPoints.getAmount());
        } else {
            throw new JsonParseException("Unknown Requirement type: " + src.getClass().getName());
        }

        return jsonObject;
    }

    @Override
    public @Nullable Requirement<?> deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        if (jsonObject.has("template")) {
            final String templateToUse = jsonObject.get("template").getAsString();
            final ActionRequirement<?, ?> requirement = INSTANCE.getRequirementTemplateManager().get(templateToUse);
            if (requirement instanceof RemotePlanetQuestRequirement || requirement instanceof RemotePlanetProgressionRequirement)
                throw new JsonParseException("Tracked/progression quests require explicit definitions, not templates: " + templateToUse);

            for (Map.Entry<String, Object> entry : requirement.getTemplateMap().entrySet()) {
                final String key = entry.getKey();
                if (!jsonObject.has(key)) continue;

                final Object value = entry.getValue();

                final Object valueToSet = ctx.deserialize(jsonObject.get(key), value.getClass());
                requirement.setTemplateValue(key, valueToSet);
            }

            return requirement;
        }

        final String type = jsonObject.get("type").getAsString();
        final String metDescription = jsonObject.get("metDescription").getAsString();
        final String notMetDescription = jsonObject.get("notMetDescription").getAsString();
        final List<String> notMetActions = jsonObject.has("notMetActions")
                ? jsonObject.getAsJsonArray("notMetActions").asList().stream()
                .map(JsonElement::getAsString)
                .toList()
                : List.of();

        return switch (type.toUpperCase()) {
            case "PROGRESSION" -> new RemotePlanetProgressionRequirement(
                    metDescription,
                    notMetDescription,
                    notMetActions,
                    jsonObject
            );
            case "EVENT_COUNT", "INVENTORY", "DISTANCE", "DURATION" -> new RemotePlanetQuestRequirement(
                    metDescription,
                    notMetDescription,
                    notMetActions,
                    QuestSpec.parse(jsonObject)
            );
            case "CONSTANT" -> {
                final boolean result = jsonObject.get("result").getAsBoolean();
                yield new ConstantRequirement(metDescription, notMetDescription, notMetActions, result);
            }
            case "PLANET_POINTS" -> {
                final int amount = jsonObject.get("amount").getAsInt();
                yield new RemotePlanetPointsRequirement(metDescription, notMetDescription, notMetActions, amount);
            }
            case "PLANET_SKILL_POINTS" -> {
                final PlanetPointsSourceType source = PlanetPointsSourceType.valueOf(jsonObject.get("source").getAsString().toUpperCase());
                final int amount = jsonObject.get("amount").getAsInt();
                final DataType dataType = DataType.valueOf(jsonObject.get("dataType").getAsString().toUpperCase());
                yield new RemotePlanetSkillPointsRequirement(metDescription, notMetDescription, notMetActions, source, amount, dataType);
            }
            case "PLANET_SKILL_SUBTYPE_POINTS" -> {
                final PlanetPointsSourceType source = PlanetPointsSourceType.valueOf(jsonObject.get("source").getAsString().toUpperCase());
                final int amount = jsonObject.get("amount").getAsInt();
                final DataType dataType = DataType.valueOf(jsonObject.get("dataType").getAsString().toUpperCase());
                final String[] subTypes = ctx.deserialize(jsonObject.get("subTypes"), String[].class);
                yield new RemotePlanetSkillSubTypePointsRequirement(metDescription, notMetDescription, notMetActions, source, amount, dataType, subTypes);
            }
            case "PLANET_BANK_BALANCE" -> {
                final long balance = jsonObject.get("balance").getAsLong();
                yield new RemotePlanetBankBalanceRequirement(metDescription, notMetDescription, notMetActions, balance);
            }
            case "REGION_UNLOCK_POINTS" -> {
                final int amount = jsonObject.get("amount").getAsInt();
                yield new RemotePlanetRegionUnlockPointsRequirement(
                        metDescription,
                        notMetDescription,
                        notMetActions,
                        amount
                );
            }
            case "PLAYER_ECONOMY" -> {
                final PREconomyType economyType = PREconomyType.valueOf(jsonObject.get("economyType").getAsString().toUpperCase());
                final long amount = jsonObject.get("amount").getAsLong();
                yield new PlayerEconomyRequirement(metDescription, notMetDescription, notMetActions, economyType, amount);
            }
            case "PLAYER_PERMISSION" -> {
                final String permission = jsonObject.get("permission").getAsString();
                final boolean status = jsonObject.get("status").getAsBoolean();
                yield new PlayerPermissionRequirement(metDescription, notMetDescription, notMetActions, permission, status);
            }
            default -> null;
        };
    }
}
