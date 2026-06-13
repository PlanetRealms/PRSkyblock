package com.planetrealms.skyblock.requirement.player;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.RequirementContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class PlayerRequirementContext implements RequirementContext {
    private final @NotNull PRPlayer player;
}
