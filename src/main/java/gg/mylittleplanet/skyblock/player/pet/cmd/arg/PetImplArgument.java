package gg.mylittleplanet.skyblock.player.pet.cmd.arg;

import gg.mylittleplanet.commandapi.arguments.ArgumentSuggestions;
import gg.mylittleplanet.commandapi.arguments.CustomArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfig;
import gg.mylittleplanet.skyblock.player.pet.config.PetImplConfigManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetImplArgument extends CustomArgument<PetImplConfig, String> {

    public PetImplArgument() {
        super(new StringArgument("pet"), info -> {
            final PetImplConfigManager manager = INSTANCE.getPetImplConfigManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("player-pet-invalid-impl").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                MLPMessages.PLAYER_PET_INVALID_IMPL.getValue(),
                                Placeholder.parsed("pet_impl", id)
                        ));
                    }
            );
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                INSTANCE.getPetImplConfigManager().getKeys()
        ));
    }
}
