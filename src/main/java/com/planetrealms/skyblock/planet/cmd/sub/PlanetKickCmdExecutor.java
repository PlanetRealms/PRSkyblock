package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.skyblock.planet.member.PlanetMemberKickService;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetMember;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.*;

public class PlanetKickCmdExecutor extends PlanetCommandExecutor {
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetMemberKickService PLANET_MEMBER_KICK_SERVICE = INSTANCE.getPlanetMemberKickService();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID targetId = args.getUnchecked(0);
        if (targetId == null) return; // this happens when action is on cooldown

        final UUID senderId = sender.getUniqueId();

        if (targetId.equals(senderId)) {
            sender.sendMessage(ColorUtils.color(PRMessages.PLANET_KICK_YOURSELF.get()));
            SOUNDS.get("planet-kick-yourself").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-kick", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-kick"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, _ -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(senderId);

            // owner of the planet cannot be kicked
            if (planetId.equals(targetId)) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLANET_KICK_OWNER.get()));
                SOUNDS.get("planet-kick-owner").play(sender);
                return;
            }

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_kick_cmd",
                    sender,
                    planetId,
                    planetInstance -> {
                        final var planetData = planetInstance.getPlanetData();
                        final RemotePlanetData remotePlanetData = RemotePlanetData.of(planetData);

                        if (!passPreKickChecks(sender, remotePlanetData, targetId))
                            return;

                        removePlayerFromPlanetData(
                                targetId,
                                planetData
                        );

                        PLANET_MEMBER_KICK_SERVICE.handlePlayerKick(
                                planetId,
                                targetId,
                                senderId,
                                planetData.getMembersUUIDs(true)
                        );
                    },
                    (server, remotePlanetData) -> {
                        if (!passPreKickChecks(sender, remotePlanetData, targetId))
                            return;

                        PLANET_MEMBER_KICK_SERVICE.kickOnPlanetOwner(
                                server,
                                planetId,
                                senderId,
                                targetId
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-kick", 1500),
                    true
            );
        }));
    }


    private boolean passPreKickChecks(Player sender, RemotePlanetData remotePlanetData, UUID targetId) {
        final RemotePlanetMember remoteMember = remotePlanetData.getMembers().get(targetId);
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetId);

        // player is not a member of the planet
        if (remoteMember == null) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-player-not-member").play(sender);
            return false;
        }

        return PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                remotePlanetData,
                PlanetMemberSettingImpl.KICK_MEMBERS
        );
    }

}
