package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.player.pet.skin.shard.PetSkinShardConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.shard.PetSkinShardConfigManager;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
