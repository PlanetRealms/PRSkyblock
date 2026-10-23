package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PlayerAttributeAction extends CustomAction<PlayerActionContext> {
    public PlayerAttributeAction() {
        super(PlayerActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(PlayerActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();

        if (player == null) return CompletableFuture.completedFuture(false);

        try {
            final String attributeKey = args[0]; // Example: "GENERIC_ATTACK_DAMAGE"
            final double amount = Double.parseDouble(args[1]);
            final String operationKey = args[2]; // ADD_NUMBER, MULTIPLY_SCALAR_1, etc.
            final long durationTicks = Long.parseLong(args[3]);

            final Attribute attribute = Registry.ATTRIBUTE.getOrThrow(NamespacedKey.minecraft(attributeKey));
            final AttributeInstance attributeInstance = player.getAttribute(attribute);

            if (attributeInstance == null) return CompletableFuture.completedFuture(false);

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

            INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, durationTicks, _ ->
                    attributeInstance.removeModifier(modifier)
            ));
        } catch (IllegalArgumentException e) {
            player.sendMessage("Invalid arguments! Check attribute, operation, and numbers.");
            DEBUG_LOGGER.error(
                    DebugSourceImpl.CUSTOM_ACTION,
                    "Error running player attribute pet ability",
                    e
            );
            return CompletableFuture.completedFuture(false);
        }

        return CompletableFuture.completedFuture(true);
    }
}
