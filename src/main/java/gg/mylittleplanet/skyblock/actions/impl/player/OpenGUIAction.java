package gg.mylittleplanet.skyblock.actions.impl.player;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.menu.gui.MenuGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class OpenGUIAction extends CustomAction<PlayerActionContext> {

    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final @NotNull MLPPlayer player = contextType.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();

        final String menuName = args[0];

        final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().get(menuName);
        if (menuConfig == null) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.MENU_NAME_INVALID.get(),
                    Placeholder.parsed("menu", menuName)
            ));
            INSTANCE.getSounds().get("menu-name-invalid").play(bukkitPlayer);
            return false;
        }

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> new MenuGUI(player, menuConfig).show(bukkitPlayer)));
        return true;
    }

    @Override
    public @NotNull Class<PlayerActionContext> getContextClass() {
        return PlayerActionContext.class;
    }
}
