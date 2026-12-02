package com.planetrealms.skyblock.meteor.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.meteor.type.MeteorType;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MeteorTypeArgument extends DataMapArgument<MeteorType> {

    public MeteorTypeArgument() {
        super("type", INSTANCE.getMeteorTypeManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                "<red>Invalid meteor type: <type>",
                Placeholder.parsed("type", input)
        );
    }
}
