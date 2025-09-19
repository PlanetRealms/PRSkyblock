package gg.mylittleplanet.skyblock.actions.impl.defaults;

import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;

public class SoundAction extends CustomAction<ActionContext> {
    @Override
    public boolean runAction(@NotNull ActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final boolean publicSound = Boolean.parseBoolean(args[0]);
        final float volume = Float.parseFloat(args[1]);
        final float pitch = Float.parseFloat(args[2]);
        final String sound = String.join(":", Arrays.copyOfRange(args, 3, args.length));

        if (publicSound) {
            final Location location = contextType.getLocation();
            location.getWorld().playSound(location, sound, volume, pitch);
        } else {
            final Entity entity = contextType.getEntity();
            entity.getWorld().playSound(entity, sound, volume, pitch);
        }
        return true;
    }

    @Override
    public @NotNull Class<ActionContext> getContextClass() {
        return ActionContext.class;
    }
}
