package gg.mylittleplanet.skyblock.planet.member;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.*;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class PlanetMember {
    private @NotNull UUID playerId;
    private long joinedPlanetTimestamp;
    private @NotNull HashMap<@NotNull PlanetMemberSettingImpl, @NotNull AbstractSetting<?>> settings;

    public PlanetMember(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.joinedPlanetTimestamp = System.currentTimeMillis();
        this.settings = new HashMap<>();
    }

    @SuppressWarnings("unchecked")
    public <T> AbstractSetting<T> getSetting(@NotNull PlanetMemberSettingImpl settingImpl) {
        final AbstractSetting<T> setting = (AbstractSetting<T>) settings.get(settingImpl);
        if (setting == null) {
            final AbstractSetting<T> newSetting = (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
            settings.put(settingImpl, newSetting);
            return newSetting;
        }

        return setting;
    }
}
