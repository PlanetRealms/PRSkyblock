package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardConfig;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardConfigManager;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetSkinShardArgument extends CustomArgument<PetSkinShardConfig, String> {

    public PetSkinShardArgument() {
        super(new StringArgument("skin"), info -> {
            final PetSkinShardConfigManager manager = INSTANCE.getPetSkinShardConfigManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    () -> CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                            "<red>Invalid skin shard id: " + id + "</red>"
                    ))
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPetSkinShardConfigManager().getKeys()
        ));
    }
}
