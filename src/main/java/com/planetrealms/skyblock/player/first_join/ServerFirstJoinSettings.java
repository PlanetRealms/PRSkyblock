package com.planetrealms.skyblock.player.first_join;

import java.util.List;

public record ServerFirstJoinSettings(
        int delayTicks,
        List<String> consoleCommands,
        List<String> playerCommands
) {}
