package com.planetrealms.skyblock.gui;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataFilesMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import com.planetrealms.skyblock.leaderboard.gui.config.PlanetLeaderboardGUIConfig;
import com.planetrealms.skyblock.planet.bin.PlanetBinGUIConfig;
import com.planetrealms.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import com.planetrealms.skyblock.player.filter.gui.PlayerFilterGUIConfig;
import com.planetrealms.skyblock.player.rank.RankGUIConfig;
import com.planetrealms.skyblock.player.vault.gui.config.PlayerVaultSearchGUIConfig;
import com.planetrealms.skyblock.trade.gui.PlayerTradeConfigGUI;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.logging.Level;
import java.util.stream.Stream;

public class GUIConfigManager extends SavingDataFilesMapManager<String, GUIConfig> {
    private static final Map<String, Class<? extends GUIConfig>> DEFAULT_FILES = Map.ofEntries(
            Map.entry("player_homes.json", GUIConfig.class),
            Map.entry("home_manage.json", GUIConfig.class),
            Map.entry("planet_member_settings.json", GUIConfig.class),
            Map.entry("planet_members.json", PlanetMembersGUIConfig.class),
            Map.entry("player_vault_list.json", GUIConfig.class),
            Map.entry("planet_settings.json", GUIConfig.class),
            Map.entry("planet_upgrades.json", GUIConfig.class),
            Map.entry("planet_regions.json", GUIConfig.class),
            Map.entry("regions/planet_region_first.json", GUIConfig.class),
            Map.entry("regions/planet_region_second.json", GUIConfig.class),
            Map.entry("planet_region_unlock.json", GUIConfig.class),
            Map.entry("planet_history.json", GUIConfig.class),
            Map.entry("planet_history_skill.json", GUIConfig.class),
            Map.entry("pet_egg.json", GUIConfig.class),
            Map.entry("player_pet_manage.json", GUIConfig.class),
            Map.entry("player_pet_slots.json", GUIConfig.class),
            Map.entry("planet_points.json", GUIConfig.class),
            Map.entry("player_trade.json", PlayerTradeConfigGUI.class),
            Map.entry("kits.json", GUIConfig.class),
            Map.entry("planet_bin.json", PlanetBinGUIConfig.class),
            Map.entry("planet_leaderboard.json", PlanetLeaderboardGUIConfig.class),
            Map.entry("player_leaderboard.json", LeaderboardGUIConfig.class),
            Map.entry("momentum_bag_preview.json", GUIConfig.class),
            Map.entry("player_filter.json", PlayerFilterGUIConfig.class),
            Map.entry("player_filter_selection.json", GUIConfig.class),
            Map.entry("auction_house.json", GUIConfig.class),
            Map.entry("auction_collection_bin.json", GUIConfig.class),
            Map.entry("auction_history.json", GUIConfig.class),
            Map.entry("my_auction_items.json", GUIConfig.class),
            Map.entry("planet_bank.json", GUIConfig.class),
            Map.entry("sell.json", GUIConfig.class),
            Map.entry("confirm_spawner_pickup.json", GUIConfig.class),
            Map.entry("planet_advertisement.json", GUIConfig.class),
            Map.entry("custom_leaderboard.json", LeaderboardGUIConfig.class),
            Map.entry("auction_confirm_listing.json", GUIConfig.class),
            Map.entry("auction_confirm_purchase.json", GUIConfig.class),
            Map.entry("planet_skills.json", GUIConfig.class),
            Map.entry("planet_skills_main.json", GUIConfig.class),
            Map.entry("player_vault_search.json", PlayerVaultSearchGUIConfig.class),
            Map.entry("planet_boosters.json", GUIConfig.class),
            Map.entry("planet_booster_list.json", GUIConfig.class),
            Map.entry("ranks.json", RankGUIConfig.class)
    );

    public GUIConfigManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "guis"),
                DEFAULT_FILES.keySet(),
                true
        );
    }

    /**
     * Use the path relative to guis/ as a key. The shared file manager only
     * uses file.getName(), causing different folders to collide.
     */
    @Override
    public boolean loadFilesAction() {
        final File folder = this.getFile();
        final boolean folderMissing = !folder.exists();
        if (!folder.exists() && !folder.mkdirs()) {
            this.getLogger().severe("Cannot create GUI folder: " + folder);
            return false;
        }

        // Preserve customized flat files when upgrading from old releases.
        for (final String name : List.of("planet_region_first.json", "planet_region_second.json")) {
            final Path oldPath = new File(folder, name).toPath();
            final Path nestedPath = new File(folder, "regions/" + name).toPath();
            if (!Files.isRegularFile(oldPath) || Files.exists(nestedPath))
                continue;
            try {
                Files.createDirectories(nestedPath.getParent());
                Files.move(oldPath, nestedPath);
            } catch (IOException exception) {
                this.getLogger().log(Level.SEVERE, "Cannot migrate GUI " + oldPath, exception);
                return false;
            }
        }

        if (folderMissing || this.isForceDefaults()) {
            for (final String filename : this.getDefaultFiles())
                this.getFileLoader().loadSingleFile(new File(folder, filename));
        }

        this.getNameToFileMap().clear();
        boolean success = true;
        try (Stream<Path> stream = Files.walk(folder.toPath())) {
            final List<Path> paths = stream
                    .filter(path -> Files.isRegularFile(path)
                            && path.getFileName().toString().endsWith(".json"))
                    .sorted()
                    .toList();

            for (final Path path : paths) {
                final String relative = folder.toPath().relativize(path)
                        .toString().replace('\\', '/');
                final String key = relative.substring(0, relative.length() - ".json".length());
                try (FileReader reader = new FileReader(path.toFile())) {
                    final GUIConfig config = this.getGson().fromJson(
                            reader, this.getTypeFromFileName(relative));
                    if (config == null)
                        throw new IllegalArgumentException("Empty GUI config: " + relative);

                    this.add(key, config);
                    this.getNameToFileMap().put(key, path.toFile());
                } catch (Exception exception) {
                    success = false;
                    this.getLogger().log(Level.SEVERE, "Failed to load GUI " + relative, exception);
                }
            }
        } catch (IOException exception) {
            this.getLogger().log(Level.SEVERE, "Failed to list GUI files", exception);
            return false;
        }
        return success;
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String path) {
        final String filename = path.substring(path.lastIndexOf('/') + 1);
        return DEFAULT_FILES.getOrDefault(path,
                DEFAULT_FILES.getOrDefault(filename, GUIConfig.class));
    }

    /**
     * Old region configs still referring to e.g. "planet_region_second"
     * resolve as long as exactly one nested GUI has that filename.
     */
    @Override
    public @NotNull GUIConfig getOrThrow(@NotNull String key) {
        final GUIConfig exact = this.get(key);
        if (exact != null)
            return exact;

        final List<String> matches = this.getKeys().stream()
                .filter(candidate -> candidate.endsWith("/" + key))
                .toList();
        if (matches.size() == 1)
            return super.getOrThrow(matches.getFirst());
        if (matches.size() > 1)
            throw new IllegalArgumentException("Ambiguous GUI '" + key
                    + "'. Use its path relative to guis/ instead.");
        throw new NoSuchElementException("GUI config not found: " + key);
    }
}
