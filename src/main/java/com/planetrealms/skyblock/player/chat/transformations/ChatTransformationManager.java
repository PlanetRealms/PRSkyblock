package com.planetrealms.skyblock.player.chat.transformations;

import com.planetrealms.skyblock.player.chat.config.ChatConfig;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatTransformationManager {

    public record TransformationGroup(String name, String permission, Map<String, String> mappings) {}

    public static List<TransformationGroup> getGroups() {
        if (!Boolean.TRUE.equals(ChatConfig.TRANSFORMATIONS_ENABLED.get())) {
            return Collections.emptyList();
        }

        ConfigurationSection section = ChatConfig.TRANSFORMATIONS_ENABLED.getConfig()
                .getConfigurationSection("transformations.groups");
        if (section == null) {
            return Collections.emptyList();
        }

        List<TransformationGroup> groups = new ArrayList<>();
        for (String groupKey : section.getKeys(false)) {
            ConfigurationSection groupSec = section.getConfigurationSection(groupKey);
            if (groupSec == null) continue;

            String permission = groupSec.getString("permission", "");
            Map<String, String> mappings = new HashMap<>();

            ConfigurationSection mappingsSec = groupSec.getConfigurationSection("mappings");
            if (mappingsSec != null) {
                for (String shortcut : mappingsSec.getKeys(false)) {
                    mappings.put(shortcut, mappingsSec.getString(shortcut, ""));
                }
            }

            groups.add(new TransformationGroup(groupKey, permission, mappings));
        }

        return groups;
    }
}
