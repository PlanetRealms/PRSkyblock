package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.skin.PetSkin;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetSkinArgument extends DataMapArgument<PetSkin> {

    public PetSkinArgument() {
        super("skin", INSTANCE.getPetSkinManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                PRMessages.PLAYER_PET_INVALID_SKIN.get(),
                Placeholder.parsed("skin", input)
        );
    }

    @Override
    protected @Nullable PRSound getInvalidSound() {
        return INSTANCE.getSounds().get("player-pet-invalid-skin");
    }
}
