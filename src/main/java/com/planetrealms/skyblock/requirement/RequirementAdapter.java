package com.planetrealms.skyblock.requirement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.requirement.defaults.impl.ConstantRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBlockBreakRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBlockPlaceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBreedRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBucketRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetConsumeRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetCraftRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetDamageRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetDistanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetDurationRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetEnchantRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetEntityBuildRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetEntityKillRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetFertilizeRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetFishCatchRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetInventoryRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetItemBreakRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetMountDeathRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetPotionBrewRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetShearRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetSmithRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetTntRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetTradeRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetXpGainRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillPointsRequirement.DataType;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetSkillSubTypePointsRequirement;
import com.planetrealms.skyblock.requirement.player.impl.PlayerEconomyRequirement;
import com.planetrealms.skyblock.requirement.player.impl.PlayerPermissionRequirement;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRJsonAdapter(value = Requirement.class, hierarchy = true)
@NotNullByDefault
public class RequirementAdapter implements JsonSerializer<Requirement<?>>, JsonDeserializer<Requirement<?>> {

    @Override
    public JsonElement serialize(Requirement<?> src, Type typeOfSrc, JsonSerializationContext ctx) {
        final JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("metDescription", src.getMetDescription());
        jsonObject.addProperty("notMetDescription", src.getNotMetDescription());
        if (src instanceof ActionRequirement<?, ?> actionRequirement)
            jsonObject.add("notMetActions", ctx.serialize(actionRequirement.getNotMetActions()));

        if (src instanceof ConstantRequirement constantRequirement) {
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
        } else if (src instanceof RemotePlanetCraftRequirement craftReq) {
            jsonObject.addProperty("type", "PLANET_CRAFT");
            if (craftReq.getMaterial() != null) jsonObject.addProperty("material", craftReq.getMaterial().name());
            if (craftReq.getMaterials() != null) jsonObject.add("materials", ctx.serialize(craftReq.getMaterials()));
            if (craftReq.isDistinct()) jsonObject.addProperty("distinct", true);
            jsonObject.addProperty("amount", craftReq.getAmount());
        } else if (src instanceof RemotePlanetBreedRequirement breedReq) {
            jsonObject.addProperty("type", "PLANET_BREED");
            jsonObject.addProperty("entity", breedReq.getEntity().name());
            jsonObject.addProperty("amount", breedReq.getAmount());
        } else if (src instanceof RemotePlanetShearRequirement shearReq) {
            jsonObject.addProperty("type", "PLANET_SHEAR");
            jsonObject.addProperty("entity", shearReq.getEntity().name());
            if (shearReq.getVariant() != null) jsonObject.addProperty("variant", shearReq.getVariant());
            jsonObject.addProperty("amount", shearReq.getAmount());
        } else if (src instanceof RemotePlanetInventoryRequirement invReq) {
            jsonObject.addProperty("type", "PLANET_INVENTORY");
            jsonObject.addProperty("key", invReq.getKey());
            if (invReq.getItems() != null) jsonObject.add("items", ctx.serialize(invReq.getItems()));
            if (invReq.getExactAny() > 0) jsonObject.addProperty("exactAny", invReq.getExactAny());
        } else if (src instanceof RemotePlanetDistanceRequirement distReq) {
            jsonObject.addProperty("type", "PLANET_DISTANCE");
            if (distReq.getVehicle() != null) jsonObject.addProperty("vehicle", distReq.getVehicle().name());
            if (distReq.getMovement() != null) jsonObject.addProperty("movement", distReq.getMovement());
            if (distReq.getSurface() != null) jsonObject.addProperty("surface", distReq.getSurface().name());
            jsonObject.addProperty("continuous", distReq.isContinuous());
            jsonObject.addProperty("amount", distReq.getAmount());
        } else if (src instanceof RemotePlanetDurationRequirement durReq) {
            jsonObject.addProperty("type", "PLANET_DURATION");
            jsonObject.addProperty("condition", durReq.getCondition());
            jsonObject.addProperty("amount", durReq.getAmount());
        } else if (src instanceof RemotePlanetBlockPlaceRequirement placeReq) {
            jsonObject.addProperty("type", "PLANET_BLOCK_PLACE");
            if (placeReq.getMaterial() != null) jsonObject.addProperty("material", placeReq.getMaterial().name());
            if (placeReq.getMaterials() != null) jsonObject.add("materials", ctx.serialize(placeReq.getMaterials()));
            if (placeReq.getX() != null) jsonObject.addProperty("x", placeReq.getX());
            if (placeReq.getY() != null) jsonObject.addProperty("y", placeReq.getY());
            if (placeReq.getZ() != null) jsonObject.addProperty("z", placeReq.getZ());
            jsonObject.addProperty("amount", placeReq.getAmount());
        } else if (src instanceof RemotePlanetEntityKillRequirement killReq) {
            jsonObject.addProperty("type", "PLANET_ENTITY_KILL");
            if (killReq.getEntity() != null) jsonObject.addProperty("entity", killReq.getEntity().name());
            if (killReq.getWeapon() != null) jsonObject.addProperty("weapon", killReq.getWeapon().name());
            jsonObject.addProperty("bareHands", killReq.isBareHands());
            jsonObject.addProperty("amount", killReq.getAmount());
        } else if (src instanceof RemotePlanetDamageRequirement dmgReq) {
            jsonObject.addProperty("type", "PLANET_DAMAGE");
            jsonObject.addProperty("cause", dmgReq.getCause().name());
            jsonObject.addProperty("health", dmgReq.getHealth());
            jsonObject.addProperty("amount", dmgReq.getAmount());
        } else if (src instanceof RemotePlanetTntRequirement tntReq) {
            jsonObject.addProperty("type", "PLANET_TNT_DETONATE");
            jsonObject.addProperty("amount", tntReq.getAmount());
        } else if (src instanceof RemotePlanetTradeRequirement tradeReq) {
            jsonObject.addProperty("type", "PLANET_TRADE");
            if (tradeReq.getSpendMaterial() != null) jsonObject.addProperty("spendMaterial", tradeReq.getSpendMaterial().name());
            if (tradeReq.getSpendMaterials() != null) jsonObject.add("spendMaterials", ctx.serialize(tradeReq.getSpendMaterials()));
            jsonObject.addProperty("amount", tradeReq.getAmount());
        } else if (src instanceof RemotePlanetEnchantRequirement enchReq) {
            jsonObject.addProperty("type", "PLANET_ENCHANT");
            jsonObject.addProperty("amount", enchReq.getAmount());
        } else if (src instanceof RemotePlanetSmithRequirement smithReq) {
            jsonObject.addProperty("type", "PLANET_SMITH");
            jsonObject.addProperty("distinctTrims", smithReq.isDistinctTrims());
            jsonObject.addProperty("amount", smithReq.getAmount());
        } else if (src instanceof RemotePlanetEntityBuildRequirement buildReq) {
            jsonObject.addProperty("type", "PLANET_ENTITY_BUILD");
            jsonObject.addProperty("entity", buildReq.getEntity().name());
            jsonObject.addProperty("amount", buildReq.getAmount());
        } else if (src instanceof RemotePlanetBucketRequirement bucketReq) {
            jsonObject.addProperty("type", "PLANET_BUCKET");
            if (bucketReq.getEntity() != null) jsonObject.addProperty("entity", bucketReq.getEntity().name());
            if (bucketReq.getMaterial() != null) jsonObject.addProperty("material", bucketReq.getMaterial().name());
            jsonObject.addProperty("distinctVariants", bucketReq.isDistinctVariants());
            jsonObject.addProperty("amount", bucketReq.getAmount());
        } else if (src instanceof RemotePlanetConsumeRequirement consumeReq) {
            jsonObject.addProperty("type", "PLANET_ITEM_CONSUME");
            if (consumeReq.getMaterial() != null) jsonObject.addProperty("material", consumeReq.getMaterial().name());
            jsonObject.addProperty("distinctFoods", consumeReq.isDistinctFoods());
            jsonObject.addProperty("amount", consumeReq.getAmount());
        } else if (src instanceof RemotePlanetFertilizeRequirement fertReq) {
            jsonObject.addProperty("type", "PLANET_FERTILIZE");
            if (fertReq.getRegion() != null) jsonObject.addProperty("region", fertReq.getRegion());
            jsonObject.addProperty("amount", fertReq.getAmount());
        } else if (src instanceof RemotePlanetPotionBrewRequirement brewReq) {
            jsonObject.addProperty("type", "PLANET_POTION_BREW");
            jsonObject.addProperty("amount", brewReq.getAmount());
        } else if (src instanceof RemotePlanetMountDeathRequirement mountReq) {
            jsonObject.addProperty("type", "PLANET_MOUNT_DEATH");
            jsonObject.addProperty("entity", mountReq.getEntity().name());
            jsonObject.addProperty("cause", mountReq.getCause().name());
            jsonObject.addProperty("amount", mountReq.getAmount());
        } else if (src instanceof RemotePlanetFishCatchRequirement fishReq) {
            jsonObject.addProperty("type", "PLANET_FISH_CATCH");
            if (fishReq.getMaterial() != null) jsonObject.addProperty("material", fishReq.getMaterial().name());
            if (fishReq.getMaterials() != null) jsonObject.add("materials", ctx.serialize(fishReq.getMaterials()));
            jsonObject.addProperty("waterCatch", fishReq.isWaterCatch());
            jsonObject.addProperty("amount", fishReq.getAmount());
        } else if (src instanceof RemotePlanetXpGainRequirement xpReq) {
            jsonObject.addProperty("type", "PLANET_XP_GAIN");
            jsonObject.addProperty("amount", xpReq.getAmount());
        } else if (src instanceof RemotePlanetBlockBreakRequirement breakReq) {
            jsonObject.addProperty("type", "PLANET_BLOCK_BREAK");
            if (breakReq.getMaterial() != null) jsonObject.addProperty("material", breakReq.getMaterial().name());
            if (breakReq.getMaterials() != null) jsonObject.add("materials", ctx.serialize(breakReq.getMaterials()));
            if (breakReq.getTool() != null) jsonObject.addProperty("tool", breakReq.getTool());
            if (breakReq.isSilkTouch()) jsonObject.addProperty("silkTouch", true);
            if (breakReq.getEffect() != null) jsonObject.addProperty("effect", breakReq.getEffect());
            jsonObject.addProperty("amount", breakReq.getAmount());
        } else if (src instanceof RemotePlanetItemBreakRequirement itemBreakReq) {
            jsonObject.addProperty("type", "PLANET_ITEM_BREAK");
            if (itemBreakReq.getMaterial() != null) jsonObject.addProperty("material", itemBreakReq.getMaterial().name());
            if (itemBreakReq.getMaterials() != null) jsonObject.add("materials", ctx.serialize(itemBreakReq.getMaterials()));
            jsonObject.addProperty("amount", itemBreakReq.getAmount());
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
            case "PLANET_CRAFT", "ITEM_CRAFT" -> {
                final Material material = hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive()
                        ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                Set<Material> materials = null;
                if (hasNonNull(jsonObject, "materials")) {
                    materials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("materials"))
                        materials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final boolean distinct = (hasNonNull(jsonObject, "distinct") && jsonObject.get("distinct").getAsBoolean())
                        || (hasNonNull(jsonObject, "aggregation") && "DISTINCT".equalsIgnoreCase(jsonObject.get("aggregation").getAsString()));
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetCraftRequirement(metDescription, notMetDescription, notMetActions, material, materials, distinct, amount);
            }
            case "PLANET_BREED", "ENTITY_BREED" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetBreedRequirement(metDescription, notMetDescription, notMetActions, entity, amount);
            }
            case "PLANET_SHEAR", "ENTITY_SHEAR" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final String variant = hasNonNull(jsonObject, "variant") ? jsonObject.get("variant").getAsString() : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetShearRequirement(metDescription, notMetDescription, notMetActions, entity, variant, amount);
            }
            case "PLANET_INVENTORY", "INVENTORY" -> {
                final String key = hasNonNull(jsonObject, "key") ? jsonObject.get("key").getAsString() : "inventory";
                Map<Material, Integer> items = null;
                if (hasNonNull(jsonObject, "items")) {
                    items = new HashMap<>();
                    for (Map.Entry<String, JsonElement> entry : jsonObject.getAsJsonObject("items").entrySet())
                        items.put(Material.valueOf(entry.getKey().toUpperCase()), entry.getValue().getAsInt());
                }
                final int exactAny = hasNonNull(jsonObject, "exactAny") ? jsonObject.get("exactAny").getAsInt() : 0;
                yield new RemotePlanetInventoryRequirement(metDescription, notMetDescription, notMetActions, key, items, exactAny);
            }
            case "PLANET_DISTANCE", "DISTANCE" -> {
                final EntityType vehicle = hasNonNull(jsonObject, "vehicle") ? EntityType.valueOf(jsonObject.get("vehicle").getAsString().toUpperCase()) : null;
                final String movement = hasNonNull(jsonObject, "movement") ? jsonObject.get("movement").getAsString() : null;
                final Material surface = hasNonNull(jsonObject, "surface") ? Material.valueOf(jsonObject.get("surface").getAsString().toUpperCase()) : null;
                final boolean continuous = hasNonNull(jsonObject, "continuous") && jsonObject.get("continuous").getAsBoolean();
                final double amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsDouble() : 1.0;
                yield new RemotePlanetDistanceRequirement(metDescription, notMetDescription, notMetActions, vehicle, movement, surface, continuous, amount);
            }
            case "PLANET_DURATION", "DURATION" -> {
                final String condition = hasNonNull(jsonObject, "condition") ? jsonObject.get("condition").getAsString() : "DEFAULT";
                final double amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsDouble() : 1.0;
                yield new RemotePlanetDurationRequirement(metDescription, notMetDescription, notMetActions, condition, amount);
            }
            case "PLANET_BLOCK_PLACE", "BLOCK_PLACE" -> {
                final Material material = hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive()
                        ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                Set<Material> materials = null;
                if (hasNonNull(jsonObject, "materials")) {
                    materials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("materials"))
                        materials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final Integer x = hasNonNull(jsonObject, "x") ? jsonObject.get("x").getAsInt() : null;
                final Integer y = hasNonNull(jsonObject, "y") ? jsonObject.get("y").getAsInt() : null;
                final Integer z = hasNonNull(jsonObject, "z") ? jsonObject.get("z").getAsInt() : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetBlockPlaceRequirement(metDescription, notMetDescription, notMetActions, material, materials, x, y, z, amount);
            }
            case "PLANET_ENTITY_KILL", "ENTITY_KILL" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final Material weapon = hasNonNull(jsonObject, "weapon") ? Material.valueOf(jsonObject.get("weapon").getAsString().toUpperCase()) : null;
                final boolean bareHands = hasNonNull(jsonObject, "bareHands") && jsonObject.get("bareHands").getAsBoolean();
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetEntityKillRequirement(metDescription, notMetDescription, notMetActions, entity, weapon, bareHands, amount);
            }
            case "PLANET_DAMAGE", "PLAYER_DAMAGE" -> {
                final DamageCause cause = DamageCause.valueOf(jsonObject.get("cause").getAsString().toUpperCase());
                final double health = hasNonNull(jsonObject, "health") ? jsonObject.get("health").getAsDouble() : 1.0;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetDamageRequirement(metDescription, notMetDescription, notMetActions, cause, health, amount);
            }
            case "PLANET_TNT_DETONATE", "TNT_DETONATE" -> {
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetTntRequirement(metDescription, notMetDescription, notMetActions, amount);
            }
            case "PLANET_TRADE", "VILLAGER_TRADE" -> {
                final Material spendMaterial = hasNonNull(jsonObject, "spendMaterial") ? Material.valueOf(jsonObject.get("spendMaterial").getAsString().toUpperCase()) : null;
                Set<Material> spendMaterials = null;
                if (hasNonNull(jsonObject, "spendMaterials")) {
                    spendMaterials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("spendMaterials"))
                        spendMaterials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetTradeRequirement(metDescription, notMetDescription, notMetActions, spendMaterial, spendMaterials, amount);
            }
            case "PLANET_ENCHANT", "ITEM_ENCHANT" -> {
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetEnchantRequirement(metDescription, notMetDescription, notMetActions, amount);
            }
            case "PLANET_SMITH", "ITEM_SMITH" -> {
                final boolean distinctTrims = hasNonNull(jsonObject, "distinctTrims") && jsonObject.get("distinctTrims").getAsBoolean();
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetSmithRequirement(metDescription, notMetDescription, notMetActions, distinctTrims, amount);
            }
            case "PLANET_ENTITY_BUILD", "ENTITY_BUILD" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetEntityBuildRequirement(metDescription, notMetDescription, notMetActions, entity, amount);
            }
            case "PLANET_BUCKET", "BUCKET_ENTITY" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final Material material = hasNonNull(jsonObject, "material") ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                final boolean distinctVariants = hasNonNull(jsonObject, "distinctVariants") && jsonObject.get("distinctVariants").getAsBoolean();
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetBucketRequirement(metDescription, notMetDescription, notMetActions, entity, material, distinctVariants, amount);
            }
            case "PLANET_ITEM_CONSUME", "ITEM_CONSUME" -> {
                Material material = null;
                if (hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive())
                    material = Material.valueOf(jsonObject.get("material").getAsString().toUpperCase());
                final boolean distinctFoods = (hasNonNull(jsonObject, "distinctFoods") && jsonObject.get("distinctFoods").getAsBoolean())
                        || (hasNonNull(jsonObject, "aggregation") && "DISTINCT".equalsIgnoreCase(jsonObject.get("aggregation").getAsString()));
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetConsumeRequirement(metDescription, notMetDescription, notMetActions, material, distinctFoods, amount);
            }
            case "PLANET_FERTILIZE", "BLOCK_FERTILIZE" -> {
                final String region = hasNonNull(jsonObject, "region") ? jsonObject.get("region").getAsString() : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetFertilizeRequirement(metDescription, notMetDescription, notMetActions, region, amount);
            }
            case "PLANET_POTION_BREW", "POTION_BREW" -> {
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetPotionBrewRequirement(metDescription, notMetDescription, notMetActions, amount);
            }
            case "PLANET_MOUNT_DEATH", "ENTITY_MOUNT_DEATH" -> {
                final EntityType entity = hasNonNull(jsonObject, "entity") ? EntityType.valueOf(jsonObject.get("entity").getAsString().toUpperCase()) : null;
                final DamageCause cause = DamageCause.valueOf(jsonObject.get("cause").getAsString().toUpperCase());
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetMountDeathRequirement(metDescription, notMetDescription, notMetActions, entity, cause, amount);
            }
            case "PLANET_FISH_CATCH", "FISH_CATCH" -> {
                final Material material = hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive()
                        ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                Set<Material> materials = null;
                if (hasNonNull(jsonObject, "materials")) {
                    materials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("materials"))
                        materials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final boolean waterCatch = hasNonNull(jsonObject, "waterCatch") && jsonObject.get("waterCatch").getAsBoolean();
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetFishCatchRequirement(metDescription, notMetDescription, notMetActions, material, materials, waterCatch, amount);
            }
            case "PLANET_XP_GAIN", "XP_GAIN" -> {
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetXpGainRequirement(metDescription, notMetDescription, notMetActions, amount);
            }
            case "PLANET_BLOCK_BREAK", "BLOCK_BREAK" -> {
                final Material material = hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive()
                        ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                Set<Material> materials = null;
                if (hasNonNull(jsonObject, "materials")) {
                    materials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("materials"))
                        materials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final String tool = hasNonNull(jsonObject, "tool") ? jsonObject.get("tool").getAsString() : (hasNonNull(jsonObject, "weapon") ? jsonObject.get("weapon").getAsString() : null);
                final boolean silkTouch = hasNonNull(jsonObject, "silkTouch") && jsonObject.get("silkTouch").getAsBoolean();
                final String effect = hasNonNull(jsonObject, "effect") ? jsonObject.get("effect").getAsString() : null;
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetBlockBreakRequirement(metDescription, notMetDescription, notMetActions, material, materials, tool, silkTouch, effect, amount);
            }
            case "PLANET_ITEM_BREAK", "ITEM_BREAK" -> {
                final Material material = hasNonNull(jsonObject, "material") && jsonObject.get("material").isJsonPrimitive()
                        ? Material.valueOf(jsonObject.get("material").getAsString().toUpperCase()) : null;
                Set<Material> materials = null;
                if (hasNonNull(jsonObject, "materials")) {
                    materials = new HashSet<>();
                    for (JsonElement el : jsonObject.getAsJsonArray("materials"))
                        materials.add(Material.valueOf(el.getAsString().toUpperCase()));
                }
                final int amount = hasNonNull(jsonObject, "amount") ? jsonObject.get("amount").getAsInt() : 1;
                yield new RemotePlanetItemBreakRequirement(metDescription, notMetDescription, notMetActions, material, materials, amount);
            }
            default -> null;
        };
    }

    private static boolean hasNonNull(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull();
    }
}
