package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.player.PlayerPointStats;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@SuppressWarnings("unchecked")
public class PlanetPointsSourceCodec<T extends PlanetPointsContext> implements Codec<PlanetPointsSource<T>> {

    @Override
    public void encode(BsonWriter writer, PlanetPointsSource<T> value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("type", value.getType().name());

        if (value instanceof AbstractPlanetPointsSource<?, ?, ?> abstractPlanetPointsSource) {
            writer.writeName("statsMap");
            final CodecRegistry registry = INSTANCE.getCodecRegistry();
            registry.get(Map.class).encode(writer, abstractPlanetPointsSource.getStatsMap(), encoderContext);
        }

        writer.writeEndDocument();
    }

    @Override
    public PlanetPointsSource<T> decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String typeStr = reader.readString("type");
        final PlanetPointsSourceType type = PlanetPointsSourceType.valueOf(typeStr);

        final CodecRegistry registry = INSTANCE.getCodecRegistry();

        reader.skipName();
        final PlanetPointsSource<T> source = (PlanetPointsSource<T>) switch (type) {
            case BLOCKS_BROKEN, ENTITY_KILLS, CROPS_FARMED -> {
                final Map<String, PlayerPointStats> statsMap = registry.get(
                        Map.class,
                        List.of(
                                new TypeToken<String>() {
                                }.getType(),
                                new TypeToken<PlayerPointStats>() {
                                }.getType()
                        )
                ).decode(reader, decoderContext);

                if (type == PlanetPointsSourceType.ENTITY_KILLS)
                    yield new EntityKillsSource(statsMap);
                else if (type == PlanetPointsSourceType.CROPS_FARMED)
                    yield new CropsFarmedSource(statsMap);
                else yield new BlocksBrokenSource(statsMap);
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