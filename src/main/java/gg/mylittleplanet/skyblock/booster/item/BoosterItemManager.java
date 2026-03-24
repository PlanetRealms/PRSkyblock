package gg.mylittleplanet.skyblock.booster.item;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Map;

public class BoosterItemManager extends SavingDataMapManager<BoosterType, ConfigItemBuilder> {
    public BoosterItemManager(@NotNull MLPSkyblock plugin,
                              @NotNull DataSavingManager dataSavingManager,
                              @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "booster_items.json"),
                new TypeToken<Map<BoosterType, ConfigItemBuilder>>(){}.getType(),
                false
        );
    }

    public @NotNull ItemStack getBoosterItem(@NotNull BoosterItem booster) {
        return this.getOrThrow(booster.getType())
                .clone()
                .setTagResolvers(
                        Placeholder.parsed("multiplier", booster.getMultiplier() + ""),
                        Placeholder.parsed("duration", booster.isPermanent()
                                ? "Permanent"
                                : TimeUtils.formatTime(booster.getDuration() / 1000))
                )
                .builder()
                .hideFlags()
                .pdcKey(BoosterItemPDC.INSTANCE, booster)
                .build();
    }
}
