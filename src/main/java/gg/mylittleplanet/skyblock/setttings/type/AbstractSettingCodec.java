package gg.mylittleplanet.skyblock.setttings.type;

import com.google.gson.reflect.TypeToken;
import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

@SuppressWarnings("unchecked")
public class AbstractSettingCodec<T> implements Codec<AbstractSetting<T>> {
    private final CodecRegistry registry;

    public AbstractSettingCodec(CodecRegistry registry) {
        this.registry = registry;
    }

    @Override
    public AbstractSetting<T> decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String implString = reader.readString("impl");
        final AbstractSettingImpl impl = AbstractSettingImpl.valueOf(implString);
        final T value = (T) registry.get(impl.getClazz()).decode(reader, decoderContext);

        reader.readEndDocument();

        return this.createSetting(impl, value);
    }

    @Override
    public void encode(BsonWriter writer, AbstractSetting<T> value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("impl", value.getImpl().name());
        writer.writeName("value");
        registry.get((Class<T>) value.getImpl().getClazz()).encode(writer, value.getValue(), encoderContext);
        writer.writeEndDocument();
    }

    @Override
    public Class<AbstractSetting<T>> getEncoderClass() {
        return (Class<AbstractSetting<T>>) new TypeToken<AbstractSetting<T>>() {}.getRawType();
    }

    private AbstractSetting<T> createSetting(AbstractSettingImpl impl, T value) {
        return (AbstractSetting<T>) switch (impl) {
            case BOOLEAN -> new BooleanSettings((Boolean) value);
            // Add cases for other setting types as needed
        };
    }
}
