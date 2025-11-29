package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.points.RemotePlanetPointsModifyEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;

@UtilityClass
public class PlanetPointsUtils {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    public static void addPoints(@NotNull UUID planetId,
                                 @NotNull PlanetPointsSourceType sourceType,
                                 @NotNull PlanetPointsContext context) {
        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer != null) {
                INSTANCE.getRemoteEventBus().postToServer(
                        new RemotePlanetPointsModifyEvent(planetId, sourceType, context),
                        targetServer
                );
                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.get(planetId, false);
            if (planetData == null) return;

            planetData.addPoints(
                    sourceType,
                    context
            );

            // only save if it's not loaded
            if (!PLANET_DATA_MANAGER.has(planetId))
                PLANET_DATA_MANAGER.saveValue(planetData);
        }));
    }

    public static void notifyMembersAboutBonusPointsPurchase(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long bonusPoints
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                MLPMessages.BONUS_POINTS_PURCHASE_NOTIFY.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("points_left", String.valueOf(bonusPoints))
        );
        final String sound = "planet-bonus-points-purchase-notify";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    SOUNDS.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bonus_points_purchase",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifyMembersAboutLevelUp(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetSkillType skillType,
            @NotNull String subtype,
            int newLevel
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.get(),
                Placeholder.parsed("level", newLevel + ""),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(skillType.name().replace("_", " "))),
                Placeholder.parsed("type", subtype));

        final String soundName = "planet-skill-level-up";
        final ConfigSound sound = SOUNDS.get(soundName);
        members.stream()
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(message);
                    sound.play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_skill_level_up",
                Map.of(
                        "skill", skillType.name(),
                        "subtype", subtype,
                        "level", newLevel + "",
                        "planetId", planetId.toString()
                )
        );
    }
}
