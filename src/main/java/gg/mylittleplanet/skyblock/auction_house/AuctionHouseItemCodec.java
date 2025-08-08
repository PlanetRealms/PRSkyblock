package gg.mylittleplanet.skyblock.auction_house;

import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class AuctionHouseItemCodec implements Codec<AuctionHouseItem> {
    private final CodecRegistry registry;
    private final Codec<UUID> uuidCodec;
    public AuctionHouseItemCodec(@NotNull CodecRegistry registry) {
        this.registry = registry;
        this.uuidCodec = registry.get(UUID.class);
    }

    @Override
    public void encode(BsonWriter writer, AuctionHouseItem value, EncoderContext encoderContext) {
        writer.writeStartDocument();

        writer.writeName("seller");
        this.uuidCodec.encode(writer, value.getSellerId(), encoderContext);

        writer.writeInt64("price", value.getPrice());
        writer.writeString("item", ItemStackUtils.toNBTString(value.getItemStack()));
        writer.writeInt64("expireTimestamp", value.getExpireTimestamp());

        writer.writeEndDocument();
    }

    @Override
    public AuctionHouseItem decode(BsonReader reader, DecoderContext decoderContext) {
        final AuctionHouseItem item = new AuctionHouseItem();

        reader.readStartDocument();
        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            String fieldName = reader.readName();
            switch (fieldName) {
                case "seller" -> item.setAuctionId(this.uuidCodec.decode(reader, decoderContext));
                case "price" -> item.setPrice(reader.readInt64());
                case "item" -> item.setItemStack(ItemStackUtils.fromNBTString(reader.readString()));
                case "expireTimestamp" -> item.setExpireTimestamp(reader.readInt64());
                case "_id" -> reader.readObjectId();
            }
        }

        reader.readEndDocument();

        return item;
    }

    @Override
    public Class<AuctionHouseItem> getEncoderClass() {
        return AuctionHouseItem.class;
    }
}