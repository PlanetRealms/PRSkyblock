package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

/**
 * Utility class to check permissions for planet members.
 * It checks if a player has the required permissions for a specific setting on a planet.
 */
@UtilityClass
public class PlanetMemberPermissionCheck {
    private static final MLPSounds SOUNDS = MLPSkyblock.INSTANCE.getSounds();

    public static boolean passPermissionCheck(@NotNull HumanEntity player,
                                              @NotNull PlanetData planetData,
                                              @NotNull PlanetMemberSettingImpl setting) {
        final UUID planetId = planetData.getPlanetId();
        final UUID playerId = player.getUniqueId();

        if (playerId.equals(planetId)) return true; // Owner always has permissions

        final PlanetMember planetMember = planetData.getMembers().get(playerId);
        if (planetMember == null) return false;

        final boolean result = Objects.equals(planetMember.getSettings().getSetting(setting).getValue(), true);

        if (!result) {
            noPermissionHandle(player);
            return false;
        }

        return true;
    }

    public static boolean passPermissionCheck(@NotNull HumanEntity player,
                                              @NotNull RemotePlanetData remotePlanetData,
                                              @NotNull PlanetMemberSettingImpl setting) {
        final UUID planetId = remotePlanetData.getPlanetId();
        final UUID playerId = player.getUniqueId();

        if (playerId.equals(planetId)) return true; // Owner always has permissions

        final RemotePlanetMember remotePlanetMember = remotePlanetData.getMembers().get(playerId);
        if (remotePlanetMember == null) return false;

        final boolean result = Objects.equals(remotePlanetMember.settings().getSetting(setting).getValue(), true);

        if (!result) {
            noPermissionHandle(player);
            return false;
        }

        return true;
    }

    public static void noPermissionHandle(@NotNull HumanEntity player) {
        player.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_MEMBER_NO_PERMISSION.getValue()
        ));
        SOUNDS.get("planet-member-no-permission").play(player);
    }
}
