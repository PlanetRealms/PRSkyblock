package gg.mylittleplanet.skyblock.gson;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import gg.mylittleplanet.commons.json.adapter.BiMapAdapter;
import gg.mylittleplanet.commons.json.adapter.ComponentAdapter;
import gg.mylittleplanet.commons.json.adapter.DateTimeFormatterAdapter;
import gg.mylittleplanet.commons.json.adapter.ModifiableAmountAdapter;
import gg.mylittleplanet.commons.modifier.ModifiableAmount;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.json.adapter.*;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility class for creating and configuring a GsonBuilder with custom adapters for various types.
 * This class provides methods to create a new GsonBuilder instance with specific serialization settings
 * and registered type adapters
 */
@UtilityClass
public class GsonHandler {

    public static @NotNull GsonBuilder newBuilder() {
        return new GsonBuilder()
                .serializeNulls()
                .enableComplexMapKeySerialization()
                .registerTypeHierarchyAdapter(Block.class, new BlockAdapter())
                .registerTypeHierarchyAdapter(World.class, new WorldAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayAdapter())
                .registerTypeAdapter(BoundingBox.class, new BoundingBoxAdapter())
                .registerTypeHierarchyAdapter(Component.class, new ComponentAdapter())
                .registerTypeAdapter(ConfigItemBuilder.class, new ConfigItemBuilderAdapter())
                .registerTypeAdapter(Location.class, new LocationAdapter(false, false))
                .registerTypeAdapter(DateTimeFormatter.class, new DateTimeFormatterAdapter())
                .registerTypeHierarchyAdapter(Sign.class, new SignAdapter())
                .registerTypeAdapter(ProtectedRegion.class, new WGRegionAdapter())
                .registerTypeHierarchyAdapter(World.class, new WorldAdapter())
                .registerTypeAdapter(ModifiableAmount.class, new ModifiableAmountAdapter())
                .registerTypeAdapter(
                        TypeToken.getParameterized(BiMap.class, UUID.class, RemotePlayerData.class).getType(),
                        new BiMapAdapter<>(HashBiMap::create, UUID.class, RemotePlayerData.class)
                );
    }

    public static @NotNull GsonBuilder withAnnotations() {
        final GsonBuilder builder = newBuilder();
        MLPAnnotationsReflection.registerGsonAdapters(MLPSkyblock.INSTANCE, MLPSkyblock.class.getPackageName(), builder);
        return builder;
    }
}
