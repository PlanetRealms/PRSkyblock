package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerSetHomeEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyLocalMembers;

public class PlanetSetHomeCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-set-home", 1500))
            return;

        final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

        final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
        final PlanetInstance planetInstance = PLANET_MANAGER.getInstanceFromWorld(sender.getWorld().getName());

        // if there is the planet loaded on a remote server the player needs to be
        // there to be able to set the home
        // he also needs to be in the planet's world
        if (targetServer != null || planetInstance == null) {
            sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
            SOUNDS.get("not-on-planet").play(sender);
            return;
        }

        final PlanetData planetData = planetInstance.getPlanetData();

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                planetData,
                PlanetMemberSettingImpl.PLANET_WARP_LOCATION_SET
        )) return;

        final Location planetHomeLoc = sender.getLocation().clone();
        planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
        planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
        planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

        final LocationData planetHome = LocationDataParser.fromBukkitLocation(planetHomeLoc);
        planetData.setPlanetHomeLocation(planetHome);

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_HOME_SET.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
        ));
        SOUNDS.get("planet-home-set").play(sender);

        notifyMembersAboutHomeSet(planetData.getMembersUUIDs(true), playerId, planetHome, true);

        // Notify members on remote servers about the warp set
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

        // this will notify the remote servers about the home set so they can
        // notify the planet members on that server about it
        remoteEventBus.post(new RemotePlanetPlayerSetHomeEvent(
                planetId,
                playerId,
                planetHome
        ));
    }

    public static void notifyMembersAboutHomeSet(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull LocationData planetHome,
            boolean deferredMessages
    ) {
        final Location planetHomeLoc = LocationDataParser.toBukkitLocation(planetHome);

        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_HOME_SET_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
        );
        final String sound = "planet-home-set-notify-members";

        notifyLocalMembers(members, callerId, msg, SOUNDS.get(sound));

        if (deferredMessages)
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_home_set",
                    Map.of()
            );
    }
}
