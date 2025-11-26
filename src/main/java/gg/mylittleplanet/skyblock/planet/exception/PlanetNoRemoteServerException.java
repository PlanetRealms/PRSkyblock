package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PlanetNoRemoteServerException extends PlanetException {

  public PlanetNoRemoteServerException(@NotNull UUID planetId) {
    super("There is no available server to host planet %s", planetId);
  }
}