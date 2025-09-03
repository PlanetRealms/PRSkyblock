package gg.mylittleplanet.skyblock.planet.remote.listener.player.member;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingsGUI;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerChangedMemberSettingEvent.class)
public class RemotePlanetPlayerChangedMemberSettingListener implements EventSubscriber<RemotePlanetPlayerChangedMemberSettingEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerChangedMemberSettingEvent event) {
        System.out.println("CHANGED SETTING EVENT RECEIVED");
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
        final PlanetMember member = planetData.getMembers().get(memberId);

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
                                     @NotNull ConfigSound sound,
                                     @NotNull PlanetMemberSettingImpl setting,
                                     @NotNull String value) {
        final String playerName = PLAYER_MANAGER.getPlayerNameById(playerId);
        final String memberName = PLAYER_MANAGER.getPlayerNameById(memberId);

        members.stream()
                .filter(member -> !member.equals(playerId) && !member.equals(memberId))
                .map(Bukkit::getPlayer)
                .filter(player -> player != null && player.isOnline())
                .forEach(member -> {
                    member.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_MEMBER_SETTING_CHANGED_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", playerName),
                            Placeholder.parsed("planet_member", memberName),
                            Placeholder.parsed("setting", setting.name()),
                            Placeholder.parsed("value", value)
                    ));
                    sound.play(member);
                });


        final Player memberPlayer = Bukkit.getPlayer(memberId);
        if (memberPlayer != null && memberPlayer.isOnline()) {
            memberPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_MEMBER_SETTING_CHANGED_NOTIFY_TARGET.getValue(),
                    Placeholder.parsed("player", playerName),
                    Placeholder.parsed("setting", setting.name()),
                    Placeholder.parsed("value", value)
            ));

            final MLPSounds sounds = INSTANCE.getSounds();
            sounds.get("planet-member-setting-changed-notify-target").play(memberPlayer);
        }
    }
}