package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;

import java.util.HashMap;

public class PlanetSettingsCodec implements Codec<PlanetSettings> {

    @Override
    public PlanetSettings decode(BsonReader reader, DecoderContext decoderContext) {
        final HashMap<PlanetSettingImpl, AbstractSetting<?>> settingsMap = new HashMap<>();
        reader.readStartDocument();
        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            String fieldName = reader.readName();
            switch (fieldName) {
                case "settingsMap":
                    reader.readStartDocument();
                    while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                        final String keyName = reader.readName();
                        final PlanetSettingImpl settingImpl = PlanetSettingImpl.valueOf(keyName);
                        final AbstractSetting<?> settingValue = MLPSkyblock.INSTANCE.getCodecRegistry().get(AbstractSetting.class)
                                .decode(reader, decoderContext);
                        settingsMap.put(settingImpl, settingValue);
                    }
                    reader.readEndDocument();
                    break;
                default:
                    reader.skipValue();
            }
        }
        reader.readEndDocument();

        return new PlanetSettings(settingsMap);
    }

    @Override
    public void encode(BsonWriter writer, PlanetSettings value, EncoderContext encoderContext) {
        writer.writeStartDocument();
        writer.writeName("settingsMap");
        writer.writeStartDocument();
        value.getSettingsMap().forEach((settingImpl, abstractSetting) -> {
            writer.writeName(settingImpl.name());
            MLPSkyblock.INSTANCE.getCodecRegistry().get(AbstractSetting.class)
                    .encode(writer, abstractSetting, encoderContext);
        });
        writer.writeEndDocument();
        writer.writeEndDocument();
    }

    @Override
    public Class<PlanetSettings> getEncoderClass() {
        return PlanetSettings.class;
    }
}