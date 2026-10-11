package com.planetrealms.skyblock.planet.remote.listener.player.member;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetUtils;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPlayerChangedMemberSettingEvent.class)
public class RemotePlanetPlayerChangedMemberSettingListener implements PlanetEventSubscriber<RemotePlanetPlayerChangedMemberSettingEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerChangedMemberSettingEvent event) {
        final UUID memberId = event.getMemberId();
        final UUID planetId = event.getPlanetId();
        final PlanetMemberSettingImpl settingImpl = event.getSetting();

        if (!planetDataManager.has(planetId)) {
            notifyMembers(
                    event.getMembers(),
                    event.getPlayerId(),
                    memberId,
                    event.getSound(),
                    settingImpl,
                    event.getValueString()
            );
            this.updateGuis(memberId);
            return;
        }

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not update member setting for member " + memberId + " on planet " + planetId + " because planet data is null in cache"
            );
            this.updateGuis(memberId);
            return;
        }

        final PlanetMember member = planetData.getMembers().get(memberId);
        if (member == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not update member setting for member " + memberId + " on planet " + planetId + " because member is null in planet data"
            );
            this.updateGuis(memberId);
            return;
        }

        // we want to update the value here so it's up to date with the data from the remote server
        // where the change was initiated from
        member.getSettings().getSetting(settingImpl).setValue(event.getValue());

        notifyMembers(
                event.getMembers(),
                event.getPlayerId(),
                memberId,
                event.getSound(),
                settingImpl,
                event.getValueString()
        );
        this.updateGuis(memberId);
    }

    private void updateGuis(UUID memberId) {
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                PlanetMemberSettingsGUI.updateGUIsFor(memberId)
        ));
    }

    public static void notifyMembers(@NotNull Set<@NotNull UUID> members,
                                     @NotNull UUID playerId,
                                     @NotNull UUID memberId,
                                     @NotNull PRSound sound,
                                     @NotNull PlanetMemberSettingImpl setting,
                                     @NotNull String value) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);
        final String memberName = PLAYER_MANAGER.getPlayerNameByIdSafe(memberId);

        final Set<UUID> filtered = members.stream()
                .filter(id -> !id.equals(memberId))
                .collect(Collectors.toSet());

        PlanetUtils.notifyLocalMembers(
                filtered,
                playerId,
                ColorUtils.color(
                        PRMessages.PLANET_MEMBER_SETTING_CHANGED_NOTIFY_MEMBERS.get(),
                        Placeholder.parsed("player", playerName),
                        Placeholder.parsed("planet_member", memberName),
                        Placeholder.parsed("setting", setting.name()),
                        Placeholder.parsed("value", value)
                ),
                sound
        );

        final Player memberPlayer = Bukkit.getPlayer(memberId);
        if (memberPlayer != null && memberPlayer.isOnline()) {
            memberPlayer.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_MEMBER_SETTING_CHANGED_NOTIFY_TARGET.get(),
                    Placeholder.parsed("player", playerName),
                    Placeholder.parsed("setting", setting.name()),
                    Placeholder.parsed("value", value)
            ));

            final PRSounds sounds = INSTANCE.getSounds();
            sounds.get("planet-member-setting-changed-notify-target").play(memberPlayer);
        }
    }
}
