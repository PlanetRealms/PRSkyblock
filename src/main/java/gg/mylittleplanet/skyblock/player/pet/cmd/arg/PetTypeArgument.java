package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetTypeConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME probably not needed?
public class PetTypeArgument extends CustomArgument<PetTypeConfig, String> {

    public PetTypeArgument() {
        super(new StringArgument("pet"), info -> {
            final PetTypeConfigManager petTypeConfigManager = INSTANCE.getPetTypeConfigManager();

            final String petType = info.input();

            return petTypeConfigManager.getOrThrow(
                    petType,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("pet-type-invalid").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PET_TYPE_INVALID.getValue(),
                                Placeholder.parsed("pet_type", petType)
                        ));
                    }
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPetTypeConfigManager().getKeys()
        ));
    }
}
