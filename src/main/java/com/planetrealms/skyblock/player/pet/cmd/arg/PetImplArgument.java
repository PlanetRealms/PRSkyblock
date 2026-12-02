package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.config.PetImplConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetImplArgument extends DataMapArgument<PetImplConfig> {

    public PetImplArgument() {
        super("pet", INSTANCE.getPetImplConfigManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                PRMessages.PLAYER_PET_INVALID_IMPL.get(),
                Placeholder.parsed("pet_impl", input)
        );
    }

    @Override
    protected @Nullable PRSound getInvalidSound() {
        return INSTANCE.getSounds().get("player-pet-invalid-impl");
    }
}
