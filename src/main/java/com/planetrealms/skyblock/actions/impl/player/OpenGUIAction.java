package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.menu.gui.MenuGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class OpenGUIAction extends CustomAction<PlayerActionContext> {

    public OpenGUIAction() {
        super(PlayerActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(PlayerActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final PRPlayer player = contextType.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();

        final String menuName = args[0];

        final MenuConfig menuConfig = INSTANCE.getMenuConfigManager().get(menuName);
        if (menuConfig == null) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    PRMessages.MENU_NAME_INVALID.get(),
                    Placeholder.parsed("menu", menuName)
            ));
            INSTANCE.getSounds().get("menu-name-invalid").play(bukkitPlayer);
            return CompletableFuture.completedFuture(false);
        }

        new MenuGUI(player, menuConfig).show(bukkitPlayer);
        return CompletableFuture.completedFuture(true);
    }
}
