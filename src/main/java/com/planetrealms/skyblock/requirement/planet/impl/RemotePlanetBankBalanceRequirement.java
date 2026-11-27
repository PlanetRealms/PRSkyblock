package com.planetrealms.skyblock.requirement.planet.impl;

import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@NotNullByDefault
public class RemotePlanetBankBalanceRequirement extends RemotePlanetRequirement<Long> {
    private long balance;

    public RemotePlanetBankBalanceRequirement(String metDescription,
                                              String notMetDescription,
                                              List<String> notMetActions,
                                              long balance) {
        super(metDescription, notMetDescription, notMetActions);
        this.balance = balance;
    }

    @Override
    public boolean isMet(RemotePlanetRequirementContext context) {
        final long currentBalance = context.getRemotePlanetData().getBankBalance();
        return currentBalance >= balance;
    }

    @Override
    public float getProgress(RemotePlanetRequirementContext object) {
        final long currentBalance = object.getRemotePlanetData().getBankBalance();
        if (balance <= 0)
            return 1.0f;

        return Math.min(1.0f, (float) currentBalance / balance);
    }

    @Override
    public @Nullable Long getCurrentValue(RemotePlanetRequirementContext object) {
        return object.getRemotePlanetData().getBankBalance();
    }

    @Override
    public String getCurrentValueString(RemotePlanetRequirementContext object) {
        return String.valueOf(this.getCurrentValue(object));
    }

    @Override
    public Map<String, String> getPlaceholders() {
        return Map.of(
                "balance", balance + ""
        );
    }

    @Override
    public Map<String, Object> getTemplateMap() {
        return Map.of(
                "balance", this.balance
        );
    }

    @Override
    public void setTemplateValue(String key, Object value) {
        if (key.equals("balance"))
            this.balance = ((Number) value).longValue();
    }
}
