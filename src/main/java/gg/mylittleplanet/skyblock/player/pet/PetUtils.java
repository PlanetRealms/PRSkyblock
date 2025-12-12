package gg.mylittleplanet.skyblock.player.pet;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PetUtils {

    public static void handleInvalidSkin(@Nullable PetSkinSlot slot, @NotNull PlayerPet playerPet, @NotNull MLPPlayer player) {
        if (slot != null)
            playerPet.getSkins().remove(slot);

        final Player bukkitPlayer = player.getOnlinePlayer();
        bukkitPlayer.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_PET_SKIN_INVALID_REMOVE_ITEM.get()
        ));
        INSTANCE.getSounds().get("player-pet-skin-invalid-remove-item").play(bukkitPlayer);
    }
}
