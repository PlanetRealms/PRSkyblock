package gg.mylittleplanet.skyblock.actions.context;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@RequiredArgsConstructor
@Getter
@Setter
public class ActionContext {
    private @NotNull Entity entity;
    private @NotNull Location location;

    public void addPlaceholders(@NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        runtimePlaceholders.put("<entity_uuid>", entity.getUniqueId().toString());
        runtimePlaceholders.put("<entity_name>", entity.getName());
        runtimePlaceholders.put("<entity_type>", entity.getType().name());
        runtimePlaceholders.put("<loc_x>", String.valueOf(location.getX()));
        runtimePlaceholders.put("<loc_y>", String.valueOf(location.getY()));
        runtimePlaceholders.put("<loc_z>", String.valueOf(location.getZ()));
        runtimePlaceholders.put("<loc_world>", location.getWorld() != null
                ? location.getWorld().getName()
                : "null"
        );
        runtimePlaceholders.put("<loc_pitch>", String.valueOf(location.getPitch()));
        runtimePlaceholders.put("<loc_yaw>", String.valueOf(location.getYaw()));
        runtimePlaceholders.put("<loc_block_x>", String.valueOf(location.getBlockX()));
        runtimePlaceholders.put("<loc_block_y>", String.valueOf(location.getBlockY()));
        runtimePlaceholders.put("<loc_block_z>", String.valueOf(location.getBlockZ()));
        runtimePlaceholders.put("<loc_block_world>", location.getBlock().getWorld() != null
                ? location.getBlock().getWorld().getName()
                : "null"
        );
        runtimePlaceholders.put("<loc_block_type>", location.getBlock().getType().name());
    }
}
