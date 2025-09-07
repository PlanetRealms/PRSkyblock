package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplTypeConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

public class PetImplTypeArgument extends CustomArgument<PetImplTypeConfig, String> {

    public PetImplTypeArgument() {
        super(new StringArgument("type"), info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            final String type = info.input();
            final PetImplTypeConfig typeConfig = implConfig.types().get(type);

            if (typeConfig == null)
                // FIXME make configurable
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        "<red>Unknown pet type: " + type + " for pet " + implConfig.id()
                ));

            return typeConfig;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            return implConfig.types().keySet();
        }));
    }
}
