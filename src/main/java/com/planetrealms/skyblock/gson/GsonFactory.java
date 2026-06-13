package com.planetrealms.skyblock.gson;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.planetrealms.commons.json.adapter.BiMapAdapter;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.reflection.PRAnnotationsReflection;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.json.AbstractBukkitGsonFactory;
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
        PRAnnotationsReflection.registerGsonAdapters(PRSkyblock.class.getClassLoader(), PRSkyblock.class.getPackageName(), builder);
        return builder;
    }
}
