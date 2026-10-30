package com.planetrealms.skyblock.cmd.access;

import com.planetrealms.protocol.sound.PRSound;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

/**
 * Access requirement and denial feedback for a command on one server type.
 * A disabled server type always denies the command, regardless of permission.
 */
@NotNullByDefault
public record CommandServerAccess(
        boolean allowed,
        @Nullable String permission,
        @Nullable String message,
        @Nullable PRSound sound
) {
}
