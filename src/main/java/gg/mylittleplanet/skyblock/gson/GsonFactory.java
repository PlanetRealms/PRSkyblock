package gg.mylittleplanet.skyblock.gson;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import gg.mylittleplanet.commons.json.adapter.BiMapAdapter;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.reflection.MLPAnnotationsReflection;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.json.AbstractBukkitGsonFactory;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class GsonFactory extends AbstractBukkitGsonFactory {

    @Override
    public @NotNull GsonBuilder newBuilder() {
        return super.newBuilder()
                .registerTypeAdapter(
                        TypeToken.getParameterized(BiMap.class, UUID.class, RemotePlayerData.class).getType(),
                        new BiMapAdapter<>(HashBiMap::create, UUID.class, RemotePlayerData.class)
                );
    }

    public @NotNull GsonBuilder withAnnotations() {
        final GsonBuilder builder = this.newBuilder();
        MLPAnnotationsReflection.registerGsonAdapters(MLPSkyblock.class.getClassLoader(), MLPSkyblock.class.getPackageName(), builder);
        return builder;
    }
}
