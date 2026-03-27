package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.tag.PlanetTagConfig;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME messages (and deferred) for the planet owner and members
public class AdminPlanetTagBlockCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String tag = (String) args.get("tag");

        final Pattern pattern = Pattern.compile(tag, Pattern.CASE_INSENSITIVE);
        final List<Pattern> banned = PlanetTagConfig.BANNED_TAGS_REGEX.get();
        banned.add(pattern);
        // FIXME this will not work cross server!!
        PlanetTagConfig.BANNED_TAGS_REGEX.set(banned);

        // Remove the tag from any planet currently using it
        for (Map.Entry<UUID, String> entry : PLANET_DATA_MANAGER.getPlanetIdToTag().entrySet()) {
            final String currentTag = entry.getValue();
            if (currentTag != null && pattern.matcher(currentTag).matches()) {
                PLANET_DATA_MANAGER.getPlanetIdToTag().put(entry.getKey(), null);
            }
        }

        SOUNDS.get("admin-planet-tag-block").play(sender);
        sender.sendMessage(ColorUtils.color(
                MLPMessage.ADMIN_PLANET_TAG_BLOCK.get(),
                Placeholder.parsed("tag", tag)
        ));
    }
}