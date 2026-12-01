package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.utils.LocationDataParser;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetSetHomeCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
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
            sender.sendMessage(ColorUtils.color(PRMessages.NOT_ON_PLANET.get()));
            SOUNDS.get("not-on-planet").play(sender);
            return;
        }

        final PlanetData planetData = planetInstance.getPlanetData();

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                planetData,
                PlanetMemberSettingImpl.PLANET_WARP_LOCATION_SET
        )) return;


        final Location loc = sender.getLocation().clone();
        final Location underFeetLoc = loc.clone().subtract(0, 1, 0);
        
        // Snap to block grid
        loc.setY(Math.floor(loc.getY()));
        underFeetLoc.setY(Math.floor(underFeetLoc.getY()));
        
        // Ground must be solid (not empty or liquid)
        if (underFeetLoc.getBlock().isEmpty() || underFeetLoc.getBlock().isLiquid()) {
            sender.sendMessage(ColorUtils.color(PRMessages.PLANET_HOME_SET_INVALID_LOC.get()));
            SOUNDS.get("planet-home-set-invalid-loc").play(sender);
            return;
        }
        
        // Body/head: no liquids (empty/air is OK)
        for (int yOffset = 0; yOffset <= 2; yOffset++) {
            Location checkLoc = loc.clone().add(0, yOffset, 0);
            if (checkLoc.getBlock().isLiquid()) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLANET_HOME_SET_INVALID_LOC.get()));
                SOUNDS.get("planet-home-set-invalid-loc").play(sender);
                return;
            }
        }


        final Location planetHomeLoc = sender.getLocation().clone();
        planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
        planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
        planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

        final LocationData planetHome = LocationDataParser.fromBukkitLocation(planetHomeLoc);
        planetData.setPlanetHomeLocation(planetHome);

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        sender.sendMessage(ColorUtils.color(
                PRMessages.PLANET_HOME_SET.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
        ));
        SOUNDS.get("planet-home-set").play(sender);

        notifyMembersAboutHomeSet(planetId, planetData.getMembersUUIDs(true), playerId, planetHome);
    }

    private static void notifyMembersAboutHomeSet(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull LocationData planetHome
    ) {
        final Location planetHomeLoc = LocationDataParser.toBukkitLocation(planetHome);

        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_HOME_SET_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
        );
        final String sound = "planet-home-set-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_home_set",
                Map.of()
        );
    }
}
