package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplConfigManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                                PRMessages.PLAYER_PET_INVALID_IMPL.get(),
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
