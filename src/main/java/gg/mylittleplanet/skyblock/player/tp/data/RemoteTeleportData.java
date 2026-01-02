package gg.mylittleplanet.skyblock.player.tp.data;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;


/**
 * Stores data about a remote teleport.
 * Used in the MLPPlayer object, but is not saved to database. This way, the next server a player connects to
 * knows where to send the player in case they're warping to a planet, teleporting, etc.
 */
@RequiredArgsConstructor
@Getter
public abstract class RemoteTeleportData<T> {
    private final @NotNull RemoteTeleportDataType dataType;
    private final @NotNull T target;

    public abstract void handleTeleport(@NotNull MLPPlayer mlpPlayer);
}
