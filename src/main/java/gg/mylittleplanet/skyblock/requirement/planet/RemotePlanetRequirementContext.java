package gg.mylittleplanet.skyblock.requirement.planet;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class RemotePlanetRequirementContext extends PlayerRequirementContext {
    private final @NotNull RemotePlanetData remotePlanetData;

    public RemotePlanetRequirementContext(@NotNull MLPPlayer player, @NotNull RemotePlanetData remotePlanetData) {
        super(player);
        this.remotePlanetData = remotePlanetData;
    }
}
