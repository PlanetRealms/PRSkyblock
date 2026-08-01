package com.planetrealms.skyblock.cmd.custom;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record CustomCommandData(@NotNull String commandName,
                                @NotNull List<@NotNull String> aliases,
                                @NotNull List<@NotNull String> actions,
                                @NotNull List<@NotNull ActionRequirement> requirements,
                                long cooldown) {
}
