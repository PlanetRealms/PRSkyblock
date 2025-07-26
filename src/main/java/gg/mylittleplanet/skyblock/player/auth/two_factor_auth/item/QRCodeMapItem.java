package gg.mylittleplanet.skyblock.player.auth.two_factor_auth.item;

import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.pdc.key.IPDCKey;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.MapImageRenderer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.List;

/**
 * Utility class to create a QR code map item for two-factor authentication setup.
 * This item displays a QR code that players can scan with their 2FA app.
 */
@UtilityClass
public class QRCodeMapItem {

    // FIXME make configurable
    public static @NotNull ItemStack getNew(@NotNull BufferedImage qrCodeImage) throws IOException {
        final ItemStack mapItem = new ItemBuilder(Material.FILLED_MAP)
                .pdcKey(Key.INSTANCE, true)
                .displayName(ColorUtils.color("<color:#00FF00>2FA QR Code Map</color>"))
                .lore(List.of(
                        ColorUtils.color("<gray>Scan this QR code"),
                        ColorUtils.color("<gray>with your 2FA app to"),
                        ColorUtils.color("<gray>set up two-factor authentication.")
                ))
                .hideFlags()
                .build();

        final MapMeta mapMeta = (MapMeta) mapItem.getItemMeta();

        // Get a new map view
        final MapView mapView = Bukkit.createMap(Bukkit.getWorlds().getFirst());

        // Clear existing renderers
        final List<MapRenderer> renderers = List.copyOf(mapView.getRenderers());
        for (MapRenderer renderer : renderers)
            mapView.removeRenderer(renderer);

        // Add our QR code renderer
        mapView.addRenderer(new MapImageRenderer(qrCodeImage));

        // Set the map ID on the item
        mapMeta.setMapView(mapView);
        mapItem.setItemMeta(mapMeta);

        return mapItem;
    }

    @Getter
    @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
    public static class Key implements IPDCKey {
        public static final Key INSTANCE = new Key();

        private final String key = "2fa_qr_code_map";
        private final PersistentDataType<?,?> type = DataType.BOOLEAN;
        private final JavaPlugin instance = MLPSkyblock.INSTANCE;
    }
}
