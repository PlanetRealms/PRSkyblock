package gg.mylittleplanet.skyblock.actions.impl.defaults;

import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SoundAction extends CustomAction<ActionContext> {
    @Override
    public boolean runAction(@NotNull ActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final boolean publicSound = Boolean.parseBoolean(args[0]);
        final String sound = args[1];
        final float volume = args.length > 2 ? Float.parseFloat(args[2]) : 1.0f;
        final float pitch = args.length > 3 ? Float.parseFloat(args[3]) : 1.0f;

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
