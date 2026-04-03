package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.tag.PlanetTagConfig;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AdminPlanetTagUnblockCmdExecutor extends PlanetCommandExecutor {

    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String tag = (String) args.get("tag");

        final List<Pattern> banned = PlanetTagConfig.BANNED_TAGS_REGEX.get();
        // FIXME this won't work cross server
        final boolean removed = banned.removeIf(pattern -> pattern.pattern().equals(tag));

        if (!removed) {
            SOUNDS.get("admin-planet-tag-unblock-not-found").play(sender);
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.ADMIN_PLANET_TAG_UNBLOCK_NOT_FOUND.get(),
                    Placeholder.parsed("tag", tag)
            ));
            return;
        }

        PlanetTagConfig.BANNED_TAGS_REGEX.set(banned);

        SOUNDS.get("admin-planet-tag-unblock").play(sender);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.ADMIN_PLANET_TAG_UNBLOCK.get(),
                Placeholder.parsed("tag", tag)
        ));
    }
}