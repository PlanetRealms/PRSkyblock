package com.planetrealms.skyblock.booster.remote;

/**
 * Only player and planet booster operations are forwarded to an authoritative server.
 * Global booster updates are broadcast as Remote events instead.
 */
public enum ForwardBoosterTarget {
    PLAYER,
    PLANET
}
