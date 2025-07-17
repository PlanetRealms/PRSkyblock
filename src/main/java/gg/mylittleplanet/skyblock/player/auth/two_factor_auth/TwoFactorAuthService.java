package gg.mylittleplanet.skyblock.player.auth.two_factor_auth;

import dev.samstevens.totp.exceptions.QrGenerationException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class TwoFactorAuthService {
    private final @NotNull TotpManager totpManager;
    private final @NotNull String issuerName;
    
    public TwoFactorAuthService(final @NotNull String issuerName) {
        this.totpManager = new TotpManager();
        this.issuerName = issuerName;
    }
    
    /**
     * Setup 2FA for a user
     */
    public @NotNull TwoFactorSetupResult setupTwoFactor(final @NotNull String playerName) throws QrGenerationException {
        final String secret = totpManager.generateSecret();
        final String qrCodeDataUri = totpManager.generateQrCodeDataUri(secret, playerName, issuerName);
        final byte[] qrCodeBytes = totpManager.generateQrCodeBytes(secret, playerName, issuerName);
        final List<String> recoveryCodes = totpManager.generateRecoveryCodes();
        
        return new TwoFactorSetupResult(secret, qrCodeDataUri, qrCodeBytes, recoveryCodes);
    }

    /**
     * Verify setup code and enable 2FA
     */
    public boolean verifyAndEnableTwoFactor(final @NotNull Player2FAData mfaData, final @NotNull String code) {
        if (mfaData.getTotpSecret() == null)
            return false;

        final boolean isValid = totpManager.verifyCode(mfaData.getTotpSecret(), code);
        if (isValid) {
            mfaData.setTwoFactorEnabled(true);
            return true;
        }
        return false;
    }
    
    /**
     * Verify TOTP code during login
     */
    public boolean verifyTotpCode(final @NotNull Player2FAData mfaData, final @NotNull String code) {
        if (!mfaData.isTwoFactorEnabled() || mfaData.getTotpSecret() == null)
            return false;
        
        return totpManager.verifyCode(mfaData.getTotpSecret(), code);
    }
    
    /**
     * Verify recovery code
     */
    public boolean verifyRecoveryCode(final @NotNull Player2FAData mfaData, final @NotNull String recoveryCode) {
        if (!mfaData.isTwoFactorEnabled() || mfaData.getRecoveryCodes() == null)
            return false;
        
        if (mfaData.getUsedRecoveryCodes().contains(recoveryCode))
            return false; // Already used
        
        if (mfaData.getRecoveryCodes().contains(recoveryCode)) {
            mfaData.getUsedRecoveryCodes().add(recoveryCode);
            return true;
        }
        
        return false;
    }
    
    /**
     * Disable 2FA for a user
     */
    public void disableTwoFactor(final @NotNull Player2FAData mfaData) {
        mfaData.setTwoFactorEnabled(false);
        mfaData.setTotpSecret(null);
        mfaData.setRecoveryCodes(null);
        mfaData.setUsedRecoveryCodes(null);
    }
    
    /**
     * Generate new recovery codes
     */
    public @Nullable List<String> regenerateRecoveryCodes(final @NotNull Player2FAData mfaData) {
        if (!mfaData.isTwoFactorEnabled()) return null;

        final List<String> newRecoveryCodes = totpManager.generateRecoveryCodes();
        mfaData.setRecoveryCodes(newRecoveryCodes);
        mfaData.setUsedRecoveryCodes(new ArrayList<>());
        
        return newRecoveryCodes;
    }
    
    /**
     * Get remaining recovery codes count
     */
    public int getRemainingRecoveryCodesCount(final @NotNull Player2FAData mfaData) {
        if (mfaData.getRecoveryCodes() == null || mfaData.getUsedRecoveryCodes() == null)
            return 0;

        return mfaData.getRecoveryCodes().size() - mfaData.getUsedRecoveryCodes().size();
    }
}