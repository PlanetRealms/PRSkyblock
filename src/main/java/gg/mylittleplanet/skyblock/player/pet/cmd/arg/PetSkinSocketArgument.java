package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocketConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.socket.PetSkinSocketConfigManager;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetSkinSocketArgument extends CustomArgument<PetSkinSocketConfig, String> {

    public PetSkinSocketArgument() {
        super(new StringArgument("skin"), info -> {
            final PetSkinSocketConfigManager manager = INSTANCE.getPetSkinSocketConfigManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            "<red>Invalid skin socket id: " + id + "</red>"
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPetSkinSocketConfigManager().getKeys()
        ));
    }
}
