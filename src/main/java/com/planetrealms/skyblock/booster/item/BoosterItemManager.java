package com.planetrealms.skyblock.booster.item;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.Map;

@NotNullByDefault
public class BoosterItemManager extends SavingDataMapManager<BoosterType, ConfigItemBuilder> {

    public BoosterItemManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "booster_items.json"),
                new TypeToken<Map<BoosterType, ConfigItemBuilder>>() {
                }.getType(),
                false
        );
    }

    public ItemStack getBoosterItem(BoosterItem booster) {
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
