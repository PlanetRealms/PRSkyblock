package gg.mylittleplanet.skyblock.planet.tag;

import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;
import java.util.regex.Pattern;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetTagConfig extends ConfigPropertyClass {

    public PlanetTagConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "planet/planet_tag.yml")));
    }

    public static final ConfigProperty<Integer> MAX_LENGTH = new ConfigProperty<>("max-length");
    public static final ConfigProperty<Integer> MIN_LENGTH = new ConfigProperty<>("min-length");
    public static final ConfigProperty<Integer> EXPIRY_MILLIS = new ConfigProperty<>("expiry-millis");
    public static final ConfigProperty<String> ALLOWED_CHARACTERS = new ConfigProperty<>("allowed-chars");
    public static final ConfigProperty<List<Pattern>> BANNED_TAGS_REGEX = new ConfigProperty<>("banned-regex", config ->
            config.getStringList("banned-tags-regex")
                    .stream()
                    .map(Pattern::compile)
                    .toList()
    ) {
        @Override
        public void set(@Nullable Object value) {
            super.set(((List<Pattern>) value).stream()
                    .map(Pattern::pattern)
                    .toList()
            );
        }
    };
}
