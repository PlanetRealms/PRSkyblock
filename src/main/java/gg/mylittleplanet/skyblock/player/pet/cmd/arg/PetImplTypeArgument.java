package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

public class PetImplTypeArgument extends CustomArgument<PetImplTypeConfig, String> {

    public PetImplTypeArgument() {
        super(new StringArgument("type"), info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            final String type = info.input();
            final PetImplTypeConfig typeConfig = implConfig.types().get(type);

            if (typeConfig == null) {
                if (info.sender() instanceof Player player)
                    MLPSkyblock.INSTANCE.getSounds().get("player-pet-invalid-type").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        MLPMessages.PLAYER_PET_INVALID_TYPE.getValue(),
                        Placeholder.parsed("pet_type", type),
                        Placeholder.parsed("pet_impl", implConfig.id())
                ));
            }

            return typeConfig;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            return implConfig.types().keySet();
        }));
    }
}
