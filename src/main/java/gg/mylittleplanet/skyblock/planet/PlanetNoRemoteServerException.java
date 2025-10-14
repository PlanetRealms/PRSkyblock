package gg.mylittleplanet.skyblock.planet;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class PlanetNoRemoteServerException extends Exception {
  private final @NotNull UUID planetId;

  public PlanetNoRemoteServerException(@NotNull UUID planetId) {
    super("There is no available server to host planet %s");
    this.planetId = planetId;
  }
}