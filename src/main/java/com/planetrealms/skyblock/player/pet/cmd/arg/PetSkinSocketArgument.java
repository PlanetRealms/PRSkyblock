package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketConfig;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketConfigManager;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
