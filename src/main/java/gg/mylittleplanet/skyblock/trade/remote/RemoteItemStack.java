package gg.mylittleplanet.skyblock.trade.remote;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

public record RemoteItemStack(@NotNull UUID uniqueId,
                              @NotNull ItemStack itemStack) {

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        RemoteItemStack that = (RemoteItemStack) object;
        return Objects.equals(uniqueId, that.uniqueId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(uniqueId);
    }
}
