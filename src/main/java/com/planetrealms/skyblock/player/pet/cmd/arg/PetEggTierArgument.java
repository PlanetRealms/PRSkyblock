package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEggTier;

public class PetEggTierArgument extends CustomArgument<PetEggTier, String> {

    public PetEggTierArgument() {
        super(new StringArgument("tier"), info -> {
            final PetEggTier tier = PetConfig.Egg.TIERS.get().get(info.input());
            if (tier == null)
                throw CustomArgumentException.fromAdventureComponent(
                        ColorUtils.color("<red>Unknown pet egg tier: " + info.input())
                );
            return tier;
        });

        this.replaceSuggestions(ArgumentSuggestions.stringCollection(info ->
                PetConfig.Egg.TIERS.get().keySet()
        ));
    }
}
