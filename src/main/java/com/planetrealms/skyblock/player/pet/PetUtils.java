package com.planetrealms.skyblock.player.pet;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PetUtils {

    public static void handleInvalidSkin(@Nullable PetSkinSlot slot, @NotNull PlayerPet playerPet, @NotNull PRPlayer player) {
        if (slot != null)
            playerPet.getSkins().remove(slot);

        final Player bukkitPlayer = player.getOnlinePlayer();
        bukkitPlayer.sendMessage(ColorUtils.color(
                PRMessages.PLAYER_PET_SKIN_INVALID_REMOVE_ITEM.get()
        ));
        INSTANCE.getSounds().get("player-pet-skin-invalid-remove-item").play(bukkitPlayer);
    }
}
