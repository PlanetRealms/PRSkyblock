package gg.mylittleplanet.skyblock.database.codec;

import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bukkit.inventory.ItemStack;

public class ItemStackCodec implements Codec<ItemStack> {

    @Override
    public void encode(BsonWriter writer, ItemStack value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("nbt", ItemStackUtils.toNBTString(value));
        writer.writeEndDocument();
    }

    @Override
    public ItemStack decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();
        String nbt = null;
        while (reader.readBsonType() != org.bson.BsonType.END_OF_DOCUMENT) {
            String name = reader.readName();
            if ("nbt".equals(name)) {
                nbt = reader.readString();
            } else {
                reader.skipValue();
            }
        }
        reader.readEndDocument();
        return nbt != null ? ItemStackUtils.fromNBTString(nbt) : null;
    }

    @Override
    public Class<ItemStack> getEncoderClass() {
        return ItemStack.class;
    }
}