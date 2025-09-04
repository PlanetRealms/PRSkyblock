package gg.mylittleplanet.skyblock.setttings.type;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

@SuppressWarnings("unchecked")
public class AbstractSettingCodec implements Codec<AbstractSetting> {
    private final CodecRegistry registry;

    public AbstractSettingCodec(CodecRegistry registry) {
        this.registry = registry;
    }

    @Override
    public AbstractSetting decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String implString = reader.readString("impl");
        final AbstractSettingImpl impl = AbstractSettingImpl.valueOf(implString);
        reader.skipName();
        final Object value = registry.get(impl.getClazz()).decode(reader, decoderContext);

        reader.readEndDocument();

        return this.createSetting(impl, value);
    }

    @Override
    public void encode(BsonWriter writer, AbstractSetting value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("impl", value.getImpl().name());
        writer.writeName("value");
        registry.get((Class) value.getImpl().getClazz()).encode(writer, value.getValue(), encoderContext);
        writer.writeEndDocument();
    }

    @Override
    public Class<AbstractSetting> getEncoderClass() {
        return AbstractSetting.class;
    }

    private AbstractSetting<?> createSetting(AbstractSettingImpl impl, Object value) {
        return switch (impl) {
            case BOOLEAN -> new BooleanSettings((Boolean) value);
            // Add cases for other setting types as needed
        };
    }
}
