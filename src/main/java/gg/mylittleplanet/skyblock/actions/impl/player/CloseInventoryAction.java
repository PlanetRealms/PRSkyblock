package gg.mylittleplanet.skyblock.actions.impl.player;

import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class CloseInventoryAction extends CustomAction<PlayerActionContext> {

    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();
        if (player == null) return false;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
        return true;
    }

    @Override
    public @NotNull Class<PlayerActionContext> getContextClass() {
        return PlayerActionContext.class;
    }
}
