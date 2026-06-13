package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.menu.gui.MenuGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class OpenGUIAction extends CustomAction<PlayerActionContext> {

    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final @NotNull PRPlayer player = contextType.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();

        final String menuName = args[0];

        final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().get(menuName);
        if (menuConfig == null) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    PRMessages.MENU_NAME_INVALID.get(),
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
