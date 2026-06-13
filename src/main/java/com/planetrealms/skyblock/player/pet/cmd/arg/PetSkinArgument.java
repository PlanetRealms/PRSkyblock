package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.skin.PetSkin;
import com.planetrealms.skyblock.player.pet.skin.PetSkinManager;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetSkinArgument extends CustomArgument<PetSkin, String> {

    public PetSkinArgument() {
        super(new StringArgument("skin"), info -> {
            final PetSkinManager manager = INSTANCE.getPetSkinManager();
            final String id = info.input();
            return manager.getOrThrow(
                    id,
                    () -> {
                        if (info.sender() instanceof Player player)
                            INSTANCE.getSounds().get("player-pet-invalid-skin").play(player);
                        return CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                                PRMessages.PLAYER_PET_INVALID_SKIN.get(),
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
