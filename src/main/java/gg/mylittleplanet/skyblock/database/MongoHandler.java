package gg.mylittleplanet.skyblock.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.mapping.MapperOptions;
import gg.mylittleplanet.skyblock.config.MLPConfig.MongoDB;
import gg.mylittleplanet.skyblock.database.codec.ItemStackCodec;
import lombok.experimental.UtilityClass;
import org.bson.UuidRepresentation;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.jetbrains.annotations.NotNull;

/**
 * Utility class for handling MongoDB connections and Morphia datastore initialization.
 * Provides methods to create a MongoDB client and configure Morphia with custom codecs.
 */
@UtilityClass
public class MongoHandler {

    public static @NotNull CodecRegistry getCodecRegistry() {
        final CodecRegistry registry = CodecRegistries.fromProviders(
                MongoClientSettings.getDefaultCodecRegistry()
        );
        // custom codecs go here
        final CodecRegistry customRegistry = CodecRegistries.fromCodecs(
                new ItemStackCodec()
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

    public static @NotNull Datastore initMongoDBAndMorphia() {
        final String uri = MongoDB.URI.getValue();
        ConnectionString connectionString;
        if (uri != null && !uri.isEmpty()) {
            // Use URI to connect
            connectionString = new ConnectionString(uri);
        } else {
            // Use individual properties to connect
            final String host = MongoDB.HOST.getValue();
            final int port = MongoDB.PORT.getValue();
            final String username = MongoDB.USERNAME.getValue();
            final String password = MongoDB.PASSWORD.getValue();
            final String authDb = MongoDB.AUTH.getValue();

            final String connectionStr = String.format(
                    "mongodb://%s:%s@%s:%d/?authSource=%s",
                    username, password, host, port, authDb
            );

            connectionString = new ConnectionString(connectionStr);
        }

        // Create MongoDB client
        final MongoClient mongoClient = MongoClients.create(MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .codecRegistry(MongoHandler.getCodecRegistry())
                .build());

//        // Create Morphia datastore without attempting to use a custom MapCodec
//        final MorphiaConfig morphiaConfig = MorphiaConfig.load()
//                .database(MongoDB.DATABASE.getValue())
//                .applyIndexes(true)
//                .storeEmpties(true)
//                .storeNulls(true)
//                .packages(List.of(this.getClass().getPackageName()))
//                .codecProvider(MorphiaHandler.getCodecRegistry())
//                .discriminatorKey(""); // Removes discriminator keys

        //noinspection removal
        final MapperOptions mapperOptions = MapperOptions.builder()
                .discriminatorKey("") //Removes discriminator keys
                .storeEmpties(true)
                .storeNulls(true)
                .build();

        return Morphia.createDatastore(mongoClient, MongoDB.DATABASE.getValue(), mapperOptions);
    }
}
