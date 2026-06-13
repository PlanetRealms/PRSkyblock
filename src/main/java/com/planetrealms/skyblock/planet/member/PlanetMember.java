package com.planetrealms.skyblock.planet.member;

import com.planetrealms.morphia.annotations.Entity;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@Getter
@Setter
@Entity
public class PlanetMember {
    private long joinedPlanetTimestamp;
    private @NotNull PlanetMemberSettings settings;

    public PlanetMember() {
        this.joinedPlanetTimestamp = System.currentTimeMillis();
        this.settings = new PlanetMemberSettings(new HashMap<>());
    }
}
