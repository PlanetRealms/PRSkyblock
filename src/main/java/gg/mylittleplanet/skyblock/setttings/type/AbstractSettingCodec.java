package gg.mylittleplanet.skyblock.setttings.type;

import gg.mylittleplanet.skyblock.setttings.SettingFactory;
import gg.mylittleplanet.skyblock.setttings.impl.EnumSettings;
import org.bson.BsonReader;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

@SuppressWarnings({"unchecked", "rawtypes"})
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

        final Object value = switch (impl) {
            case ENUM -> {
                final String className = reader.readString("clazz");
                final Class<?> enumClass;
                try {
                    enumClass = Class.forName(className);
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("Enum class not found: " + className, e);
                }
                if (!enumClass.isEnum())
                    throw new RuntimeException("Class is not an enum: " + className);

                yield Enum.valueOf((Class<Enum>) enumClass, reader.readString("value"));
            }
            default -> {
                reader.skipName();
                yield registry.get(impl.getClazz()).decode(reader, decoderContext);
            }
        };

        reader.readEndDocument();

        return SettingFactory.createSetting(impl, value);
    }

    @Override
    public void encode(BsonWriter writer, AbstractSetting value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeString("impl", value.getImpl().name());
        switch (value.getImpl()) {
            case ENUM -> writer.writeString("clazz", ((EnumSettings<?>) value).getEnumClass().getName());
        }
        writer.writeName("value");
        registry.get((Class) value.getImpl().getClazz()).encode(writer, value.getValue(), encoderContext);
        writer.writeEndDocument();
    }

    @Override
    public Class<AbstractSetting> getEncoderClass() {
        return AbstractSetting.class;
    }
}
