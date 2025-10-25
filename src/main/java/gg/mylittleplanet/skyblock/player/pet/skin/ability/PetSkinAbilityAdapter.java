package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.PlayerAttribute;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv.BlockDropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv.EntityDropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.potion.PotionEffectType;

import java.lang.reflect.Type;
import java.util.List;

@MLPJsonAdapter(value = PetSkinAbility.class, hierarchy = true)
public class PetSkinAbilityAdapter implements JsonDeserializer<PetSkinAbility> {

    @Override
    public PetSkinAbility deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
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
            case "MOMENTUM_TIME" -> {
                final float multiplier = jsonObject.get("multiplier").getAsFloat();

                yield new MomentumTimeAbility(chance, multiplier);
            }
            case "DOUBLE_ORE" -> new DoubleOreAbility(chance);
            case "GRID_MINE" -> {
                final int width = jsonObject.get("width").getAsInt();
                final int height = jsonObject.get("height").getAsInt();
                final int depth = jsonObject.get("depth").getAsInt();
                yield new GridMineAbility(chance, width, height, depth);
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
                final PlayerAttribute attribute = ctx.deserialize(jsonObject.get("attribute"), PlayerAttribute.class);
                final PlayerAttribute.Operation operation = ctx.deserialize(jsonObject.get("operation"), PlayerAttribute.Operation.class);
                final Number amount = jsonObject.get("amount").getAsNumber();
                yield new CustomAttributeAbility(chance, attribute, operation, amount);
            }
            default -> throw new JsonParseException("Unknown PetSkinAbility type: " + type);
        };
    }
}
