package gg.mylittleplanet.skyblock.player.home.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@ConfigPropertyClass
public class PlayerHomeConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/home/player_home_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "gui.title");
        public static final ConfigItemBuilder HOME_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.home-button"));
        public static final ConfigItemBuilder UNLOCKED_SLOT_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.unlocked-slot-button"));
        public static final ConfigItemBuilder LOCKED_SLOT_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui.locked-slot-button"));
    }

    public static class ManageGUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "manage-gui.title");
        public static final ConfigProperty<Integer> ROWS = new ConfigProperty<>(CONFIG_FILE, "manage-gui.rows");
        public static final ConfigItemBuilder DELETE_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("manage-gui.delete-button"));
        public static final ConfigProperty<Integer> DELETE_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "manage-gui.delete-button.slot");
        public static final ConfigItemBuilder RENAME_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("manage-gui.rename-button"));
        public static final ConfigProperty<Integer> RENAME_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "manage-gui.rename-button.slot");
        public static final ConfigItemBuilder PICK_ICON_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("manage-gui.pick-icon-button"));
        public static final ConfigProperty<Integer> PICK_ICON_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "manage-gui.pick-icon-button.slot");
        public static final ConfigItemBuilder BACK_BUTTON = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("manage-gui.back-button"));
        public static final ConfigProperty<Integer> BACK_BUTTON_SLOT = new ConfigProperty<>(CONFIG_FILE, "manage-gui.back-button.slot");
    }

    public static class IconPickerGUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "pick-icon-gui.title");
        public static final List<ConfigItemBuilder> ICONS = new ArrayList<>();

        static {
            for (String i : CONFIG_FILE.getConfigurationSection("pick-icon-gui.icons").getKeys(false)) {
                final ConfigurationSection icon = CONFIG_FILE.getConfigurationSection("pick-icon-gui.icons." + i);
                final ConfigItemBuilder itemBuilder = new ConfigItemBuilder(icon);
                ICONS.add(itemBuilder);
            }
        }
    }
}
