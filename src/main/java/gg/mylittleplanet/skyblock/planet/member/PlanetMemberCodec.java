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
import java.util.Map;
import java.util.UUID;

public class PlanetMemberCodec implements Codec<PlanetMember> {

    @Override
    public void encode(BsonWriter writer, PlanetMember value, EncoderContext encoderContext) {
        writer.writeStartDocument();

        writer.writeString("playerId", value.getPlayerId().toString());

        writer.writeStartDocument("settings");
        for (Map.Entry<PlanetMemberSettingImpl, AbstractSetting<?>> entry : value.getSettings().entrySet()) {
            writer.writeName(entry.getKey().name());

            final Codec<AbstractSetting> abstractSettingCodec = MLPSkyblock.INSTANCE.getCodecRegistry().get(AbstractSetting.class);
            abstractSettingCodec.encode(writer, entry.getValue(), encoderContext);
        }
        writer.writeEndDocument();

        writer.writeEndDocument();
    }

    @Override
    public PlanetMember decode(BsonReader reader, DecoderContext decoderContext) {
        reader.readStartDocument();

        final String playerIdStr = reader.readString("playerId");
        final UUID playerId = UUID.fromString(playerIdStr);
        final PlanetMember member = new PlanetMember(playerId);

        final Map<PlanetMemberSettingImpl, AbstractSetting<?>> settings = new HashMap<>();

        reader.readName("settings");
        reader.readStartDocument();

        while (reader.readBsonType() != BsonType.END_OF_DOCUMENT) {
            final String settingName = reader.getCurrentName();
            final PlanetMemberSettingImpl settingImpl = PlanetMemberSettingImpl.valueOf(settingName);

            final Codec<AbstractSetting> abstractSettingCodec = MLPSkyblock.INSTANCE.getCodecRegistry().get(AbstractSetting.class);
            final AbstractSetting<?> setting = abstractSettingCodec.decode(reader, decoderContext);

            settings.put(settingImpl, setting);
        }
        reader.readEndDocument();

        member.setSettings(settings);
        reader.readEndDocument();

        return member;
    }

    @Override
    public Class<PlanetMember> getEncoderClass() {
        return PlanetMember.class;
    }
}