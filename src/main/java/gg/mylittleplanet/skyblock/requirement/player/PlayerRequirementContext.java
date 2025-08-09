package gg.mylittleplanet.skyblock.requirement.player;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.RequirementContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class PlayerRequirementContext implements RequirementContext {
    private final @NotNull MLPPlayer player;
}
