package gg.mylittleplanet.skyblock.planet.cmd.sub.visitor;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetVisitorInviteCmdExecutor extends PlanetCommandExecutor {
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-invite"))
            return;

        final String visitorName = args.getUnchecked(0);
        assert visitorName != null;

        final String visitorInviteCooldownKey = "planet-visitor-invite-" + visitorName.toLowerCase();

        if (COOLDOWN_MANAGER.isOnCooldown(sender, visitorInviteCooldownKey)) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_VISITOR_INVITE_COOLDOWN.get(),
                    Placeholder.parsed("player", visitorName),
                    Placeholder.parsed("time", TimeUtils.formatTime(
                            COOLDOWN_MANAGER.getRemainingCooldown(sender, visitorInviteCooldownKey) / 1000)
                    )
            ));
            SOUNDS.get("planet-visitor-invite-cooldown").play(sender);
            return;
        }

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-invite", 1000))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final AtomicBoolean checkPass = new AtomicBoolean(true);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_invite_cmd",
                    sender,
                    planetId,
                    planet -> {
                        if (!Boolean.TRUE.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue()))
                            checkPass.set(false);
                    },
                    (server, remotePlanetData) -> {
                        if (!Boolean.TRUE.equals(remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_WARP).getValue()))
                            checkPass.set(false);
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-invite", 3000),
                    true
            );

            if (!checkPass.get()) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_VISITOR_INVITE_WARP_NOT_PUBLIC.get()));
                SOUNDS.get("planet-visitor-invite-warp-not-public").play(sender);
                return;
            }

            final UUID visitorId = PLAYER_MANAGER.getPlayerIdByName(visitorName);
            assert visitorId != null;

            PLAYER_MANAGER.sendMessageToProxyPlayers(
                    Set.of(visitorId),
                    ColorUtils.color(
                            MLPMessages.PLANET_VISITOR_INVITE.get(),
                            Placeholder.parsed("planet_owner", PLAYER_MANAGER.getPlayerNameByIdSafe(planetId))
                    )
            );
            PLAYER_MANAGER.sendSoundToProxyPlayers(
                    Set.of(visitorId),
                    SOUNDS.get("planet-visitor-invite")
            );

            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_VISITOR_INVITED.get(),
                    Placeholder.parsed("player", visitorName)
            ));
            SOUNDS.get("planet-visitor-invited").play(sender);

            COOLDOWN_MANAGER.addActionCooldown(sender, visitorInviteCooldownKey, 15000);
        }));
    }
}
