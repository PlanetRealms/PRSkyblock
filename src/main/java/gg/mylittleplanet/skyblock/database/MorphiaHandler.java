package gg.mylittleplanet.skyblock.database;

import com.mongodb.MongoClientSettings;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.jetbrains.annotations.NotNull;

public class MorphiaHandler {

    public static @NotNull CodecRegistry getCodecRegistry() {
        final CodecRegistry registry = CodecRegistries.fromProviders(
                MongoClientSettings.getDefaultCodecRegistry()
        );
        // custom codecs go here
        final CodecRegistry customRegistry = CodecRegistries.fromCodecs(
        );

        // needs to be after customRegistry, otherwise it will try first the pojo codec instead of the custom one
        final CodecRegistry pojoCodecRegistry = CodecRegistries.fromProviders(
                PojoCodecProvider.builder()
                        .automatic(true)
                        .build()
        );

        return CodecRegistries.fromRegistries(
                customRegistry, registry, pojoCodecRegistry
        );
    }
}
