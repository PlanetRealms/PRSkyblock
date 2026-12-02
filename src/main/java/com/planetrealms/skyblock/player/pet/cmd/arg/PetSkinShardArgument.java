package com.planetrealms.skyblock.player.pet.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.player.pet.skin.shard.PetSkinShardConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetSkinShardArgument extends DataMapArgument<PetSkinShardConfig> {

    public PetSkinShardArgument() {
        super("skin", INSTANCE.getPetSkinShardConfigManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color("<red>Invalid skin shard id: " + input + "</red>");
    }
}
