package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.bin.BinnedItem;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bson.*;
import org.bson.codecs.Codec;
import org.bson.codecs.DecoderContext;
import org.bson.codecs.EncoderContext;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.*;

public class PlanetDataCodec implements Codec<PlanetData> {

    @Override
    public PlanetData decode(BsonReader reader, DecoderContext decoderContext) {
    System.out.println("PLANET DATA CODEC DECODE CALLED");
        final CodecRegistry codecRegistry = MLPSkyblock.INSTANCE.getCodecRegistry();
        final Document document = codecRegistry.get(Document.class).decode(reader, decoderContext);

        final PlanetData planetData = new PlanetData(
                document.get("_id", UUID.class),
                document.getString("templateName")
        );

        // Decode location data
        final Document savedLocationsDoc = document.get("savedPlayerLocations", Document.class);
        if (savedLocationsDoc != null) {
            final Map<UUID, LocationData> savedLocations = new HashMap<>();
            for (String key : savedLocationsDoc.keySet()) {
                final UUID playerId = UUID.fromString(key);
                final Document locDoc = savedLocationsDoc.get(key, Document.class);
                final LocationData locationData = decodeLocationData(locDoc);
                savedLocations.put(playerId, locationData);
            }
            planetData.setSavedPlayerLocations(savedLocations);
        }

        // Decode members
        final List<Document> membersDocList = document.getList("members", Document.class);
        if (membersDocList != null) {
            final Set<PlanetMember> members = new HashSet<>();
            for (Document memberDoc : membersDocList) {
                final PlanetMember member = codecRegistry.get(PlanetMember.class)
                        .decode(new BsonDocumentReader(memberDoc.toBsonDocument()), decoderContext);
                members.add(member);
            }
            planetData.setMembers(members);
        }

        // Decode binned items
        final List<Document> binnedItemsDocList = document.getList("binnedItems", Document.class);
        if (binnedItemsDocList != null) {
            final List<BinnedItem> binnedItems = new ArrayList<>();
            for (Document itemDoc : binnedItemsDocList) {
                final BinnedItem item = codecRegistry.get(BinnedItem.class)
                        .decode(new BsonDocumentReader(itemDoc.toBsonDocument()), decoderContext);
                binnedItems.add(item);
            }
            planetData.setBinnedItems(binnedItems);
        }

        // Decode home location
        final Document homeLocDoc = document.get("planetHomeLocation", Document.class);
        if (homeLocDoc != null) {
            final LocationData homeLocation = decodeLocationData(homeLocDoc);
            planetData.setPlanetHomeLocation(homeLocation);
        }

        // Decode planet points
        final Document pointsDoc = document.get("planetPoints", Document.class);
        if (pointsDoc != null) {
            final PlanetPoints points = codecRegistry.get(PlanetPoints.class)
                    .decode(new BsonDocumentReader(pointsDoc.toBsonDocument()), decoderContext);
            planetData.setPlanetPoints(points);
        }

        // Decode planet level
        final Integer level = document.getInteger("planetLevel");
        if (level != null) {
            planetData.setPlanetLevel(level);
        }

        // Decode settings
        final Document settingsDoc = document.get("settings", Document.class);
        if (settingsDoc != null) {
            final Map<PlanetSettingImpl, AbstractSetting<?>> settings = new HashMap<>();
            for (String key : settingsDoc.keySet()) {
                try {
                    final PlanetSettingImpl settingImpl = PlanetSettingImpl.valueOf(key);
                    final Document settingDoc = settingsDoc.get(key, Document.class);
                    final AbstractSetting<?> setting = codecRegistry.get(AbstractSetting.class)
                            .decode(new BsonDocumentReader(settingDoc.toBsonDocument()), decoderContext);
                    settings.put(settingImpl, setting);
                } catch (IllegalArgumentException e) {
                    // Skip invalid setting keys
                }
            }
            planetData.setSettings(settings);
        }

        return planetData;
    }

    private LocationData decodeLocationData(Document doc) {
        if (doc == null) return null;

        final CodecRegistry codecRegistry = MLPSkyblock.INSTANCE.getCodecRegistry();
        return codecRegistry.get(LocationData.class)
                .decode(new BsonDocumentReader(doc.toBsonDocument()), DecoderContext.builder().build());
    }

    @Override
    public void encode(BsonWriter writer, PlanetData planetData, EncoderContext encoderContext) {
        final CodecRegistry codecRegistry = MLPSkyblock.INSTANCE.getCodecRegistry();
        final Document document = new Document();

        document.put("_id", planetData.getPlanetId());
        document.put("templateName", planetData.getTemplateName());

        // Encode location data
        final Document savedLocationsDoc = new Document();
        for (Map.Entry<UUID, LocationData> entry : planetData.getSavedPlayerLocations().entrySet()) {
            final BsonDocument locDoc = encodeLocationData(entry.getValue());
            savedLocationsDoc.put(entry.getKey().toString(), locDoc);
        }
        document.put("savedPlayerLocations", savedLocationsDoc);

        // Encode members
        final List<BsonDocument> membersDocList = new ArrayList<>();
        for (PlanetMember member : planetData.getMembers()) {
            final BsonDocument memberDoc = new BsonDocument();
            codecRegistry.get(PlanetMember.class).encode(
                    new BsonDocumentWriter(memberDoc), member, encoderContext);
            membersDocList.add(memberDoc);
        }
        document.put("members", membersDocList);

        // Encode binned items
        final List<BsonDocument> binnedItemsDocList = new ArrayList<>();
        for (BinnedItem item : planetData.getBinnedItems()) {
            final BsonDocument itemDoc = new BsonDocument();
            codecRegistry.get(BinnedItem.class).encode(
                    new BsonDocumentWriter(itemDoc), item, encoderContext);
            binnedItemsDocList.add(itemDoc);
        }
        document.put("binnedItems", binnedItemsDocList);

        // Encode home location
        final BsonDocument homeLocDoc = encodeLocationData(planetData.getPlanetHomeLocation());
        document.put("planetHomeLocation", homeLocDoc);

        // Encode planet points
        final BsonDocument pointsDoc = new BsonDocument();
        codecRegistry.get(PlanetPoints.class).encode(
                new BsonDocumentWriter(pointsDoc), planetData.getPlanetPoints(), encoderContext);
        document.put("planetPoints", pointsDoc);

        // Encode planet level
        document.put("planetLevel", planetData.getPlanetLevel());

        // Encode settings
        final BsonDocument settingsDoc = new BsonDocument();
        for (Map.Entry<PlanetSettingImpl, AbstractSetting<?>> entry : planetData.getSettings().entrySet()) {
            final BsonDocument settingDoc = new BsonDocument();
            codecRegistry.get(AbstractSetting.class).encode(
                    new BsonDocumentWriter(settingDoc), entry.getValue(), encoderContext);
            settingsDoc.put(entry.getKey().name(), settingDoc);
        }
        document.put("settings", settingsDoc);

        // Write the document
        codecRegistry.get(Document.class).encode(writer, document, encoderContext);
    }

    private BsonDocument encodeLocationData(LocationData locationData) {
        if (locationData == null) return null;

        final CodecRegistry codecRegistry = MLPSkyblock.INSTANCE.getCodecRegistry();

        final BsonDocument doc = new BsonDocument();
        final BsonDocumentWriter writer = new BsonDocumentWriter(doc);
        
        codecRegistry.get(LocationData.class).encode(writer, locationData, EncoderContext.builder().build());
        return doc;
    }

    @Override
    public Class<PlanetData> getEncoderClass() {
        return PlanetData.class;
    }
}