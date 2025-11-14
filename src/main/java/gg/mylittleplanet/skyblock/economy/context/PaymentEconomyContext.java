package gg.mylittleplanet.skyblock.economy.context;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class PaymentEconomyContext extends EconomyContext {
    private final @NotNull UUID sourceId;

    public PaymentEconomyContext(@NotNull UUID sourceId) {
        super(EconomyAction.PAYMENT);
        this.sourceId = sourceId;
    }
}
