package gg.mylittleplanet.skyblock.gui;

import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataFilesMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.leaderboard.gui.config.LeaderboardGUIConfig;
import gg.mylittleplanet.skyblock.leaderboard.gui.config.PlanetLeaderboardGUIConfig;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinGUIConfig;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUIConfig;
import gg.mylittleplanet.skyblock.player.filter.gui.PlayerFilterGUIConfig;
import gg.mylittleplanet.skyblock.player.rank.RankGUIConfig;
import gg.mylittleplanet.skyblock.player.vault.gui.config.PlayerVaultSearchGUIConfig;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeConfigGUI;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.lang.reflect.Type;
import java.util.Map;

public class GUIConfigManager extends SavingDataFilesMapManager<String, GUIConfig> {
    private static final Map<String, Class<? extends GUIConfig>> DEFAULT_FILES = Map.ofEntries(
            Map.entry("player_homes.json", GUIConfig.class),
            Map.entry("home_manage.json", GUIConfig.class),
            Map.entry("planet_member_settings.json", GUIConfig.class),
            Map.entry("planet_members.json", PlanetMembersGUIConfig.class),
            Map.entry("player_vault_list.json", GUIConfig.class),
            Map.entry("planet_settings.json", GUIConfig.class),
            Map.entry("planet_upgrades.json", GUIConfig.class),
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

    public GUIConfigManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "guis"),
                DEFAULT_FILES.keySet(),
                true
        );
    }

    @Override
    public @NotNull Type getTypeFromFileName(@NotNull String key) {
        return DEFAULT_FILES.get(key);
    }
}
