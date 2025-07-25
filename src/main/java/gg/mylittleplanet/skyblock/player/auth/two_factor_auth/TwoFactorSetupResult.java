package gg.mylittleplanet.skyblock.player.auth.two_factor_auth;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Result of setting up two-factor authentication, containing the secret, QR code data URI,
 * QR code bytes, and recovery codes.
 */
public record TwoFactorSetupResult(@NotNull String secret,
                                   @NotNull String qrCodeDataUri,
                                   byte @NotNull [] qrCodeBytes,
                                   @NotNull List<String> recoveryCodes) {

}