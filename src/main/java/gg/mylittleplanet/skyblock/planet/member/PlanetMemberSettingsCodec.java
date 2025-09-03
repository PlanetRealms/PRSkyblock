package gg.mylittleplanet.skyblock.planet.member;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import org.bson.BsonReader;
import org.bson.BsonType;
import org.bson.BsonWriter;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;

import java.util.HashMap;

public class PlanetMemberSettingsCodec implements Codec<PlanetMemberSettings> {

    @Override
    public PlanetMemberSettings decode(BsonReader reader, DecoderContext decoderContext) {
        HashMap<PlanetMemberSettingImpl, AbstractSetting<?>> settingsMap = new HashMap<>();
        reader.readStartDocument();
        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            String fieldName = reader.readName();
            switch (fieldName) {
                case "settingsMap":
                    reader.readStartDocument();
                    while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
                        // Deserialize key; adjust the method for correct resolution
                        String keyName = reader.readName();
                        PlanetMemberSettingImpl settingImpl = PlanetMemberSettingImpl.valueOf(keyName);
                        // You likely need a custom mechanism here to read each AbstractSetting<?> value
                        AbstractSetting<?> settingValue = MLPSkyblock.INSTANCE.getCodecRegistry().get(AbstractSetting.class)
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
        PlanetMemberSettings settings = new PlanetMemberSettings(settingsMap);
        return settings;
    }

    @Override
    public void encode(BsonWriter writer, PlanetMemberSettings value, EncoderContext encoderContext) {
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
    public Class<PlanetMemberSettings> getEncoderClass() {
        return PlanetMemberSettings.class;
    }
}