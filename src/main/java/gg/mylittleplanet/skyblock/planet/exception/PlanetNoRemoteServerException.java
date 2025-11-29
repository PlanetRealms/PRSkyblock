package gg.mylittleplanet.skyblock.planet.exception;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Exception thrown when there is no available remote server to host a planet.
 * Usually this is sent when we try to forward planet load to a server but there are none available.
 * Should preferably never happen if server hosting is properly configured.
 */
public class PlanetNoRemoteServerException extends PlanetException {

  public PlanetNoRemoteServerException(@NotNull UUID planetId) {
    super("There is no available server to host planet %s", planetId);
  }
}