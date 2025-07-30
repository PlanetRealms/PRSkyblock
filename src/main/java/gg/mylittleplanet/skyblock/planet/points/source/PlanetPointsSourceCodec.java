package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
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

        if (value instanceof BlocksBrokenSource blocksBrokenSource) {
            writer.writeName("blocksBroken");
            System.out.println("SERIALIZE MAP = " + blocksBrokenSource.getBlocksBroken());
            registry.get(Map.class).encode(writer, blocksBrokenSource.getBlocksBroken(), encoderContext);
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
                System.out.println("DESERIALIZED MAP = " + blocksBroken);
                yield new BlocksBrokenSource(blocksBroken);
            }
        };

        reader.readEndDocument();

        return source;
    }

    @Override
    public Class<PlanetPointsSource<T>> getEncoderClass() {
        return (Class<PlanetPointsSource<T>>) new TypeToken<PlanetPointsSource<T>>() {}.getRawType();
    }
}