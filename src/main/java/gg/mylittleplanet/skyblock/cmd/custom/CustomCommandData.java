package gg.mylittleplanet.skyblock.cmd.custom;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record CustomCommandData(@NotNull String commandName,
                                @NotNull List<@NotNull String> actions) {
}
