package gg.mylittleplanet.skyblock.planet.points.source;

import com.google.common.reflect.TypeToken;
import gg.mylittleplanet.skyblock.planet.points.source.impl.blocks_broken.BlocksBrokenSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.crops_farmed.CropsFarmedSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.entity_kills.EntityKillsSource;
import gg.mylittleplanet.skyblock.planet.points.source.impl.fish_caught.FishCaughtSource;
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
public class PlanetPointsSourceCodec implements Codec<PlanetPointsSource<?>> {

    @Override
    public void encode(BsonWriter writer, PlanetPointsSource<?> value, EncoderContext encoderContext) {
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
    public PlanetPointsSource<?> decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String typeStr = reader.readString("type");
        final PlanetPointsSourceType type = PlanetPointsSourceType.valueOf(typeStr);

        final CodecRegistry registry = INSTANCE.getCodecRegistry();

        reader.skipName();

        final Map<String, PlayerPointStats> statsMap = registry.get(
                Map.class,
                List.of(
                        new TypeToken<String>() {
                        }.getType(),
                        new TypeToken<PlayerPointStats>() {
                        }.getType()
                )
        ).decode(reader, decoderContext);

        final PlanetPointsSource<?> source = switch (type) {
            case BLOCKS_BROKEN -> new BlocksBrokenSource(statsMap);
            case ENTITY_KILLS -> new EntityKillsSource(statsMap);
            case CROPS_FARMED -> new CropsFarmedSource(statsMap);
            case FISH_CAUGHT -> new FishCaughtSource(statsMap);
        };

        reader.readEndDocument();

        return source;
    }

    @Override
    public Class<PlanetPointsSource<?>> getEncoderClass() {
        return (Class<PlanetPointsSource<?>>) new TypeToken<PlanetPointsSource<?>>() {
        }.getRawType();
    }
}