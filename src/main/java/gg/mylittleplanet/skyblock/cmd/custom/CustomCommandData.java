package gg.mylittleplanet.skyblock.cmd.custom;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record CustomCommandData(@NotNull String commandName,
                                @NotNull List<@NotNull String> actions,
                                @NotNull List<@NotNull ActionRequirement> requirements,
                                long cooldown) {
}
