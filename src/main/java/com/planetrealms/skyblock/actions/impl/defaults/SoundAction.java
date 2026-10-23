package com.planetrealms.skyblock.actions.impl.defaults;

import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.ActionContext;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class SoundAction extends CustomAction<ActionContext> {

    public SoundAction() {
        super(ActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(ActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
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
        return CompletableFuture.completedFuture(true);
    }
}
