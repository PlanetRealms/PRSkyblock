package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;

public class PetImplArgument extends CustomArgument<PetImplConfig, String> {

    public PetImplArgument() {
        super(new StringArgument("pet"), info -> {
            final PetImplConfigManager manager = MLPSkyblock.INSTANCE.getPetImplConfigManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    // FIXME make configurable
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            "<red>Unknown pet type: " + id
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                MLPSkyblock.INSTANCE.getPetImplConfigManager().getKeys()
        ));
    }
}
