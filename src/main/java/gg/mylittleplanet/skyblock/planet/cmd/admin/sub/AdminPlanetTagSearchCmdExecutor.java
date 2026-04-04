package gg.mylittleplanet.skyblock.planet.cmd.admin.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.PastesDevUtil;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AdminPlanetTagSearchCmdExecutor extends PlanetCommandExecutor {
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final Pattern tagPattern = args.getUnchecked(0);
        assert tagPattern != null;
        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            // Compile a list of planets with tags matching this pattern
            final Map<UUID, String> matchedPlanets = PLANET_DATA_MANAGER.getPlanetIdToTag().entrySet().stream()
                    .filter(entry -> tagPattern.matcher(entry.getValue()).matches())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            
            final CompletableFuture<String> mapUpload;
            final CompletableFuture<String> uuidUpload;

            if (matchedPlanets.isEmpty()) {
                mapUpload = CompletableFuture.completedFuture("N/A");
                uuidUpload = CompletableFuture.completedFuture("N/A");
            } else {
                final String mapPasteContent = matchedPlanets.entrySet().stream()
                        .map(e -> e.getKey() + ": " + e.getValue())
                        .collect(Collectors.joining("\n"));
                final String uuidPasteContent = matchedPlanets.keySet().stream()
                        .map(UUID::toString)
                        .collect(Collectors.joining("\n"));
                mapUpload = PastesDevUtil.uploadAsync(mapPasteContent, "text/plain");
                uuidUpload = PastesDevUtil.uploadAsync(uuidPasteContent, "text/plain");
            }

            CompletableFuture.allOf(mapUpload, uuidUpload)
                    .thenRun(() -> {
                        final String mapLink = mapUpload.join();
                        final String uuidLink = uuidUpload.join();
                        sender.sendMessage(ColorUtils.color(
                                MLPMessages.ADMIN_PLANET_TAG_SEARCH.get(),
                                Placeholder.parsed("tag", tagPattern.pattern()),
                                Placeholder.parsed("count", String.valueOf(matchedPlanets.size())),
                                Placeholder.parsed("map_link", mapLink),
                                Placeholder.parsed("uuid_link", uuidLink)
                        ));
                        SOUNDS.get("admin-planet-tag-search").play(sender);
                    })
                    .exceptionally(ex -> {
                        ErrorLog.unexpectedError(
                                DebugSourceImpl.PLANET_TAG,
                                "Failed to upload matching planets list to pastes.dev for regex: " + tagPattern.pattern(),
                                ex
                        );
                        return null;
                    });
        }));
    }
}