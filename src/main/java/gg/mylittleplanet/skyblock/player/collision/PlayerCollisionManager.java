package gg.mylittleplanet.skyblock.player.collision;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.jetbrains.annotations.NotNull;

public class PlayerCollisionManager {
    private static final String TEAM_NAME = "collision_players";

    private final Team team;

    public PlayerCollisionManager() {
        final Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();

        final Team existing = scoreboard.getTeam(TEAM_NAME);
        if (existing != null)
            existing.unregister();

        this.team = scoreboard.registerNewTeam(TEAM_NAME);
        this.team.setOption(Team.Option.COLLISION_RULE, Team.OptionStatus.FOR_OTHER_TEAMS);
    }

    public void setCollisionRules(@NotNull Player player) {
        this.team.addPlayer(player);
    }

    public void removePlayer(@NotNull Player player) {
        this.team.removePlayer(player);
    }
}
