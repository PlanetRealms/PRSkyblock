package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AttributeAbilityHandler extends PetSkinAbilityHandler<AttributeAbility, AttributeAbilityContext> {

    @Override
    public void handle(@NotNull AttributeAbility ability, @NotNull AttributeAbilityContext context) {
        final String modifierName = "pet_skin_attribute_modifier_" + UUID.randomUUID();
        final NamespacedKey modifierKey = new NamespacedKey(INSTANCE, modifierName);

        final MLPPlayer mlpPlayer = context.getPetInstance().getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final var attributeInstance = player.getAttribute(ability.getAttribute());

        final AttributeModifier modifier = new AttributeModifier(
                modifierKey,
                ability.getAmount(),
                ability.getOperation()
        );
        attributeInstance.addModifier(modifier);
    }
}
