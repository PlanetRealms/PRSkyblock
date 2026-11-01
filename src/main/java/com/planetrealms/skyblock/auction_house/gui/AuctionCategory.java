package com.planetrealms.skyblock.auction_house.gui;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;

@Getter
@RequiredArgsConstructor
@NotNullByDefault
public enum AuctionCategory {
    ALL("All"),
    BREWING("Brewing"),
    BUILDING_BLOCKS("Building Blocks"),
    COMBAT("Combat"),
    DECORATIONS("Decorations"),
    TOOLS("Tools"),
    FOOD("Food"),
    REDSTONE("Redstone"),
    TRANSPORTATION("Transportation"),
    MISC("Misc");

    private final String displayName;

    public boolean matches(Material material) {
        return this == ALL || categoryOf(material) == this;
    }

    private static AuctionCategory categoryOf(Material material) {
        final String name = material.name();

        if (name.contains("POTION") || isOneOf(name,
                "BREWING_STAND", "BLAZE_POWDER", "GHAST_TEAR", "NETHER_WART",
                "GLISTERING_MELON_SLICE", "FERMENTED_SPIDER_EYE", "DRAGON_BREATH", "GLASS_BOTTLE"))
            return BREWING;

        if (hasSuffix(name, "_SWORD", "_HELMET", "_CHESTPLATE", "_LEGGINGS", "_BOOTS", "_ARROW")
                || isOneOf(name, "BOW", "CROSSBOW", "TRIDENT", "MACE", "SHIELD", "ELYTRA"))
            return COMBAT;

        if (name.contains("REDSTONE") || hasSuffix(name, "_BUTTON", "_PRESSURE_PLATE", "_PISTON",
                "_REPEATER", "_COMPARATOR") || isOneOf(name, "OBSERVER", "DISPENSER",
                "DROPPER", "HOPPER", "LEVER", "TRIPWIRE_HOOK", "DAYLIGHT_DETECTOR",
                "TARGET", "NOTE_BLOCK", "LECTERN", "SCULK_SENSOR", "CALIBRATED_SCULK_SENSOR"))
            return REDSTONE;

        if (hasSuffix(name, "_BOAT", "_RAFT", "_MINECART", "_HORSE_ARMOR")
                || isOneOf(name, "MINECART", "SADDLE", "CARROT_ON_A_STICK", "WARPED_FUNGUS_ON_A_STICK"))
            return TRANSPORTATION;

        if (hasSuffix(name, "_PICKAXE", "_AXE", "_HOE", "_SHOVEL")
                || isOneOf(name, "SHEARS", "FLINT_AND_STEEL", "FISHING_ROD", "BRUSH",
                "COMPASS", "RECOVERY_COMPASS", "CLOCK", "LEAD", "SPYGLASS"))
            return TOOLS;

        if (material.isEdible()) return FOOD;

        if (hasSuffix(name, "_BANNER", "_CARPET", "_FLOWER", "_BED", "_CANDLE",
                "_POT", "_HEAD", "_SKULL") || isOneOf(name,
                "PAINTING", "ITEM_FRAME", "GLOW_ITEM_FRAME", "FLOWER_POT", "ARMOR_STAND"))
            return DECORATIONS;

        return material.isBlock() ? BUILDING_BLOCKS : MISC;
    }

    private static boolean hasSuffix(String name, String... suffixes) {
        for (String suffix : suffixes)
            if (name.endsWith(suffix)) return true;
        return false;
    }

    private static boolean isOneOf(String name, String... candidates) {
        for (String candidate : candidates)
            if (name.equals(candidate)) return true;
        return false;
    }
}
