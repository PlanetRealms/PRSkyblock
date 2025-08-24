package gg.mylittleplanet.skyblock.pet;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public class PlayerPetInstance {
    private final @NotNull Mob mob;
    private final @NotNull MLPPlayer player;
}
