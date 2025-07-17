package gg.mylittleplanet.skyblock.player.auth.two_factor_auth;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record TwoFactorSetupResult(@NotNull String secret,
                                   @NotNull String qrCodeDataUri,
                                   byte @NotNull [] qrCodeBytes,
                                   @NotNull List<String> recoveryCodes) {

}