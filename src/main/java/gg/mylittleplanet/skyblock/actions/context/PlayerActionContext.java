package gg.mylittleplanet.skyblock.actions.context;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlayerActionContext extends ActionContext {
    private final @NotNull MLPPlayer player;

    public PlayerActionContext(@NotNull MLPPlayer player) {
        super(player.getOnlinePlayer(), player.getOnlinePlayer().getLocation().clone());
        this.player = player;
    }

    @Override
    public void addPlaceholders(@NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        super.addPlaceholders(runtimePlaceholders);

        final Player player = this.player.getOnlinePlayer();
        // technically "<entity_name>" is already a placeholder but this is clearer for the user since it's consistent
        // with other placeholders
        runtimePlaceholders.put("<player>", player.getName());
    }
}
