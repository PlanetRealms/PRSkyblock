package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.skin.socket.PetSkinSocketConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetSkinSocketArgument extends DataMapArgument<PetSkinSocketConfig> {

    public PetSkinSocketArgument() {
        super("skin", INSTANCE.getPetSkinSocketConfigManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color("<red>Invalid skin socket id: " + input + "</red>");
    }
}
