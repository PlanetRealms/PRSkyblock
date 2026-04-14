package gg.mylittleplanet.skyblock.ability;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.commons.modifier.ModifierType;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.block_convert.BlockConvertAbility;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbility;
import gg.mylittleplanet.skyblock.ability.impl.crop_trampling.CropTramplingAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_head.DropHeadAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbility;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.ability.impl.lava_fishing.LavaFishingAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.place.ReplantAbility;
import gg.mylittleplanet.skyblock.ability.impl.no_hunger.NoHungerAbility;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.protocol.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Type;
import java.util.List;

@MLPJsonAdapter(value = Ability.class, hierarchy = true)
public class AbilityAdapter implements JsonDeserializer<Ability> {

    @Override
    public Ability deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();
        final String type = jsonObject.get("type").getAsString();
        final float chance = jsonObject.get("chance").getAsFloat() / 100f;

        return switch (type) {
            case "KILL_STACKED" -> {
                final int amount = jsonObject.get("amount").getAsInt();
                yield new KillStackedAbility(chance, amount);
            }
            case "CUSTOM_ACTION" -> {
                final List<String> actions = ctx.deserialize(jsonObject.get("actions"), new TypeToken<List<String>>() {
                }.getType());
                yield new CustomActionAbility(chance, actions);
            }
            case "ATTRIBUTE" -> {
                final Attribute attribute = Registry.ATTRIBUTE.getOrThrow(NamespacedKey.minecraft(jsonObject.get("attribute").getAsString()));
                final AttributeModifier.Operation operation = AttributeModifier.Operation.valueOf(jsonObject.get("operation").getAsString());
                final float amount = jsonObject.get("amount").getAsFloat();
                yield new AttributeAbility(chance, attribute, operation, amount);
            }
            case "POTION" -> {
                final PotionEffectType effectType = Registry.POTION_EFFECT_TYPE.getOrThrow(NamespacedKey.minecraft(jsonObject.get("effect").getAsString()));
                final int amplifier = jsonObject.get("amplifier").getAsInt();

                yield new PotionAbility(chance, effectType, amplifier);
            }
            case "MULTI_MINE" -> {
                final int amount = jsonObject.get("amount").getAsInt();
                final List<Material> blacklist = jsonObject.has("blacklist")
                        ? ctx.deserialize(jsonObject.get("blacklist"), new TypeToken<List<Material>>() {
                }.getType())
                        : List.of();
                final List<Material> whitelist = jsonObject.has("whitelist")
                        ? ctx.deserialize(jsonObject.get("whitelist"), new TypeToken<List<Material>>() {
                }.getType())
                        : List.of();

                yield new MultiMineAbility(chance, amount, whitelist, blacklist);
            }
            case "GRID_MINE" -> {
                final int width = jsonObject.get("width").getAsInt();
                final GridMineAbility.Mode mode = ctx.deserialize(jsonObject.get("mode"), GridMineAbility.Mode.class);
                final int height = jsonObject.get("height").getAsInt();
                final int depth = jsonObject.get("depth").getAsInt();
                final List<Material> whitelist = jsonObject.has("whitelist")
                        ? ctx.deserialize(jsonObject.get("whitelist"), new TypeToken<List<Material>>() {
                }.getType())
                        : List.of();
                yield new GridMineAbility(chance, mode, width, height, depth, whitelist);
            }
            case "SMELT" -> {
                final SmeltAbility.DropType enumDropType = ctx.deserialize(jsonObject.get("dropType"), SmeltAbility.DropType.class);
                yield new SmeltAbility(chance, enumDropType);
            }
            case "DROP_TO_INV" -> {
                final DropToInvAbility.Type enumType = ctx.deserialize(jsonObject.get("dropType"), DropToInvAbility.Type.class);
                yield new DropToInvAbility(chance, enumType);
            }
            case "CUSTOM_ATTRIBUTE" -> {
                final String attribute = jsonObject.get("attribute").getAsString();
                final ModifierType operation = ctx.deserialize(jsonObject.get("operation"), ModifierType.class);
                final Number amount = jsonObject.get("amount").getAsNumber();
                yield new CustomAttributeAbility(chance, attribute, operation, amount);
            }
            case "MULTI_LOOT" -> {
                final MultiLootAbility.LootType lootType = ctx.deserialize(jsonObject.get("lootType"), MultiLootAbility.LootType.class);
                final int amount = jsonObject.get("amount").getAsInt();
                yield new MultiLootAbility(chance, lootType, amount);
            }
            case "CANCEL_DAMAGE" -> {
                final EntityDamageEvent.DamageCause damageCause = EntityDamageEvent.DamageCause.valueOf(jsonObject.get("damageCause").getAsString());
                yield new CancelDamageAbility(chance, damageCause);
            }
            case "REPLANT" -> new ReplantAbility(chance);
            case "HOLD" -> {
                final List<Material> items = ctx.deserialize(jsonObject.get("items"), new TypeToken<List<Material>>() {
                }.getType());
                final List<Ability> abilities = ctx.deserialize(jsonObject.get("abilities"), new TypeToken<List<Ability>>() {
                }.getType());
                yield new HoldAbility(chance, items, abilities);
            }
            case "NO_HUNGER" -> new NoHungerAbility(chance);
            case "CROP_TRAMPLING" -> new CropTramplingAbility(chance);
            case "DROP_HEAD" -> new DropHeadAbility(chance);
            case "BLOCK_CONVERT" -> new BlockConvertAbility(chance);
            case "GRINDING_ACTION" -> {
                final PlanetSkillType skillType = ctx.deserialize(jsonObject.get("skillType"), PlanetSkillType.class);
                final List<String> actions = ctx.deserialize(jsonObject.get("actions"), new TypeToken<List<String>>() {
                }.getType());
                yield new GrindingActionAbility(chance, skillType, actions);
            }
            case "SELL_BOOST" -> {
                final List<Material> items = ctx.deserialize(jsonObject.get("items"), new TypeToken<List<Material>>() {
                }.getType());
                final float multiplier = jsonObject.get("multiplier").getAsFloat();
                yield new SellBoostAbility(chance, items, multiplier);
            }
            case "LAVA_FISHING" -> {
                final float timeMultiplier = jsonObject.get("timePercentage").getAsFloat() / 100f;
                yield new LavaFishingAbility(chance, timeMultiplier);
            }
            default -> throw new JsonParseException("Unknown PetSkinAbility type: " + type);
        };
    }
}
