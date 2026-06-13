package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.skyblock.player.pet.config.PetImplTypeConfig;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

public class PetImplTypeArgument extends CustomArgument<PetImplTypeConfig, String> {

    public PetImplTypeArgument() {
        super(new StringArgument("type"), info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            final String type = info.input();
            final PetImplTypeConfig typeConfig = implConfig.types().get(type);

            if (typeConfig == null) {
                if (info.sender() instanceof Player player)
                    PRSkyblock.INSTANCE.getSounds().get("player-pet-invalid-type").play(player);
                throw CustomArgumentException.fromAdventureComponent(ColorUtils.color(
                        PRMessages.PLAYER_PET_INVALID_TYPE.get(),
                        Placeholder.parsed("pet_type", type),
                        Placeholder.parsed("pet_impl", implConfig.id())
                ));
            }

            return typeConfig;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info -> {
            final PetImplConfig implConfig = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
            return implConfig.types().keySet();
        }));
    }
}
