package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@SuppressWarnings("unchecked")
public class PlanetPointsSourceCodec<T extends PlanetPointsContext> implements Codec<PlanetPointsSource<T>> {
    private final CodecRegistry registry;

    public PlanetPointsSourceCodec(@NotNull CodecRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void encode(BsonWriter writer, PlanetPointsSource<T> value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("type", value.getType().name());

        switch (value) {
            case BlocksBrokenSource blocksBrokenSource -> {
                writer.writeName("blocksBroken");
                registry.get(Map.class).encode(writer, blocksBrokenSource.getBlocksBroken(), encoderContext);
            }
            case EntityKillsSource entityKillsSource -> {
                writer.writeName("entityKills");
                registry.get(Map.class).encode(writer, entityKillsSource.getEntityKills(), encoderContext);
            }
            case CropsFarmedSource cropsFarmedSource -> {
                writer.writeName("cropsFarmed");
                registry.get(Map.class).encode(writer, cropsFarmedSource.getCropsFarmed(), encoderContext);
            }
            default -> {
            }
        }

        writer.writeEndDocument();
    }

    @Override
    public PlanetPointsSource<T> decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String typeStr = reader.readString("type");
        final PlanetPointsSourceType type = PlanetPointsSourceType.valueOf(typeStr);
        final PlanetPointsSource<T> source = (PlanetPointsSource<T>) switch (type) {
            case BLOCKS_BROKEN -> {
                final Map<String, Integer> blocksBroken = registry.get(Map.class).decode(reader, decoderContext);
                yield new BlocksBrokenSource(blocksBroken);
            }
            case ENTITY_KILLS -> {
                final Map<String, Integer> entityKills = registry.get(Map.class).decode(reader, decoderContext);
                yield new EntityKillsSource(entityKills);
            }
            case CROPS_FARMED -> {
                final Map<String, Integer> cropsFarmed = registry.get(Map.class).decode(reader, decoderContext);
                yield new CropsFarmedSource(cropsFarmed);
            }
        };

        reader.readEndDocument();

        return source;
    }

    @Override
    public Class<PlanetPointsSource<T>> getEncoderClass() {
        return (Class<PlanetPointsSource<T>>) new TypeToken<PlanetPointsSource<T>>() {
        }.getRawType();
    }
}