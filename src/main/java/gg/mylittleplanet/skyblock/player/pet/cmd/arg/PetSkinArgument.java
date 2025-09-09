package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetSkinArgument extends CustomArgument<PetSkin, String> {

    public PetSkinArgument() {
        super(new StringArgument("pet"), info -> {
            final PetSkinManager manager = INSTANCE.getPetSkinManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("player-pet-invalid-skin").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PLAYER_PET_INVALID_SKIN.getValue(),
                                Placeholder.parsed("skin", id)
                        ));
                    }
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPetSkinManager().getKeys()
        ));
    }
}
