package gg.mylittleplanet.skyblock.planet.points.source.player;

import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;

import java.util.HashMap;

public class PlayerPointStatsCodec implements Codec<PlayerPointStats> {

    @Override
    public PlayerPointStats decode(BsonReader reader, DecoderContext decoderContext) {
        final HashMap<String, Float> pointsFromSources = new HashMap<>();
        final HashMap<String, Integer> countsFromSources = new HashMap<>();
        
        reader.readStartDocument();
        
        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            final String fieldName = reader.readName();
            
            switch (fieldName) {
                case "pointsFromSources":
                    reader.readStartDocument();
                    while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                        final String key = reader.readName();
                        final float value = (float) reader.readDouble();
                        pointsFromSources.put(key, value);
                    }
                    reader.readEndDocument();
                    break;
                case "countsFromSources":
                    reader.readStartDocument();
                    while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                        final String key = reader.readName();
                        final int value = reader.readInt32();
                        countsFromSources.put(key, value);
                    }
                    reader.readEndDocument();
                    break;
                default:
                    reader.skipValue();
            }
        }
        
        reader.readEndDocument();
        return new PlayerPointStats(pointsFromSources, countsFromSources);
    }

    @Override
    public void encode(BsonWriter writer, PlayerPointStats value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        
        writer.writeName("pointsFromSources");
        writer.writeStartDocument();
        value.getPointsFromSources().forEach((key, val) -> {
            writer.writeName(key);
            writer.writeDouble(val);
        });
        writer.writeEndDocument();
        
        writer.writeName("countsFromSources");
        writer.writeStartDocument();
        value.getCountsFromSources().forEach((key, val) -> {
            writer.writeName(key);
            writer.writeInt32(val);
        });
        writer.writeEndDocument();
        
        writer.writeEndDocument();
    }

    @Override
    public Class<PlayerPointStats> getEncoderClass() {
        return PlayerPointStats.class;
    }
}