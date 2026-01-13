package gg.mylittleplanet.skyblock.actions.impl.player;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerAttributeAction extends CustomAction<PlayerActionContext> {
    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();

        if (player == null) return false;

        try {
            final String attributeKey = args[0]; // Example: "GENERIC_ATTACK_DAMAGE"
            final double amount = Double.parseDouble(args[1]);
            final String operationKey = args[2]; // ADD_NUMBER, MULTIPLY_SCALAR_1, etc.
            final long durationTicks = Long.parseLong(args[3]);

            final Attribute attribute = Registry.ATTRIBUTE.getOrThrow(NamespacedKey.minecraft(attributeKey));
            final AttributeInstance attributeInstance = player.getAttribute(attribute);

            if (attributeInstance == null) return false;

            final AttributeModifier.Operation operation = AttributeModifier.Operation.valueOf(operationKey);
            // Each time, create a modifier with a unique name and UUID
            final String modifierName = "player_attribute_modifier_" + UUID.randomUUID();
            final NamespacedKey modifierKey = new NamespacedKey(INSTANCE, modifierName);

            final AttributeModifier modifier = new AttributeModifier(
                    modifierKey,
                    amount,
                    operation
            );
            attributeInstance.addModifier(modifier);

            INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, durationTicks, ctx ->
                    attributeInstance.removeModifier(modifier)
            ));
        } catch (IllegalArgumentException e) {
            player.sendMessage("Invalid arguments! Check attribute, operation, and numbers.");
            DEBUG_LOGGER.error(
                    DebugSourceImpl.CUSTOM_ACTION,
                    "Error running player attribute pet ability",
                    e
            );
            return false;
        }

        return true;
    }

    @Override
    public @NotNull Class<PlayerActionContext> getContextClass() {
        return PlayerActionContext.class;
    }
}
