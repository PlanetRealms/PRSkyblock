package gg.mylittleplanet.skyblock.planet.points;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;

import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("rawtypes")
public class PlanetPointsCodec implements Codec<PlanetPoints> {

    @Override
    public PlanetPoints decode(BsonReader reader, DecoderContext decoderContext) {
        if (reader.getCurrentBsonType() == BsonType.NULL) {
            reader.readNull();
            return null;
        }

        reader.readStartDocument();

        final Map<PlanetPointsSourceType, PlanetPointsSource<?>> sources = new HashMap<>();

        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            final String fieldName = reader.readName();

            if ("sources".equals(fieldName)) {
                reader.readStartDocument();

                while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                    final String sourceKey = reader.readName();
                    final PlanetPointsSourceType sourceType = PlanetPointsSourceType.valueOf(sourceKey);

                    // Get the appropriate source codec
                    final Codec<PlanetPointsSource> sourceCodec = MLPSkyblock.INSTANCE.getCodecRegistry().get(PlanetPointsSource.class);
                    final PlanetPointsSource<?> source = sourceCodec.decode(reader, decoderContext);

                    sources.put(sourceType, source);
                }

                reader.readEndDocument();
            } else {
                // Skip any other fields we don't recognize
                reader.skipValue();
            }
        }

        reader.readEndDocument();

        return new PlanetPoints(sources);
    }

    @Override
    public void encode(BsonWriter writer, PlanetPoints value, EncoderContext encoderContext) {
        if (value == null) {
            writer.writeNull();
            return;
        }

        writer.writeStartDocument();

        if (value.getSources() != null) {
            writer.writeName("sources");
            writer.writeStartDocument();

            for (Map.Entry<PlanetPointsSourceType, PlanetPointsSource<?>> entry : value.getSources().entrySet()) {
                writer.writeName(entry.getKey().name());

                // Get the appropriate source codec
                final Codec<PlanetPointsSource> sourceCodec = MLPSkyblock.INSTANCE.getCodecRegistry().get(PlanetPointsSource.class);
                sourceCodec.encode(writer, entry.getValue(), encoderContext);
            }

            writer.writeEndDocument();
        }

        writer.writeEndDocument();
    }

    @Override
    public Class<PlanetPoints> getEncoderClass() {
        return PlanetPoints.class;
    }
}