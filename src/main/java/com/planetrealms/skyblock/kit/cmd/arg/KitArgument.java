package com.planetrealms.skyblock.kit.cmd.arg;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.kit.config.KitConfig;
import com.planetrealms.toolkit.command.arg.DataMapArgument;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class KitArgument extends DataMapArgument<KitConfig> {

    public KitArgument() {
        super("kit", INSTANCE.getKitConfigManager());
    }

    @Override
    protected @NotNull Component getInvalidMessage(@NotNull String input) {
        return ColorUtils.color(
                PRMessages.KIT_NAME_INVALID.get(),
                Placeholder.parsed("kit_name", input)
        );
    }

    @Override
    protected @Nullable PRSound getInvalidSound() {
        return INSTANCE.getSounds().get("kit-name-invalid");
    }
}
