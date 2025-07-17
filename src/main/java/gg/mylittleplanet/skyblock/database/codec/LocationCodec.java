package gg.mylittleplanet.skyblock.database.codec;

import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class LocationCodec implements Codec<Location> {

    @Override
    public void encode(final BsonWriter writer, final Location location, final EncoderContext encoderContext) {
        writer.writeStartDocument();

        writer.writeString("world", location.getWorld() != null ? location.getWorld().getName() : null);
        writer.writeDouble("x", location.getX());
        writer.writeDouble("y", location.getY());
        writer.writeDouble("z", location.getZ());
        writer.writeDouble("yaw", location.getYaw());
        writer.writeDouble("pitch", location.getPitch());

        writer.writeEndDocument();
    }

    @Override
    public Location decode(final BsonReader reader, final DecoderContext decoderContext) {
        reader.readStartDocument();

        String worldName = null;
        double x = 0, y = 0, z = 0;
        float yaw = 0, pitch = 0; // Changed to float type

        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            String fieldName = reader.readName();
            switch (fieldName) {
                case "world":
                    worldName = reader.readString();
                    break;
                case "x":
                    x = reader.readDouble();
                    break;
                case "y":
                    y = reader.readDouble();
                    break;
                case "z":
                    z = reader.readDouble();
                    break;
                case "yaw":
                    yaw = (float) reader.readDouble();
                    break;
                case "pitch":
                    pitch = (float) reader.readDouble();
                    break;
                default:
                    reader.skipValue();
            }
        }

        reader.readEndDocument();

        World world = worldName != null ? Bukkit.getWorld(worldName) : null;
        return new Location(world, x, y, z, yaw, pitch);
    }

    @Override
    public Class<Location> getEncoderClass() {
        return Location.class;
    }
}