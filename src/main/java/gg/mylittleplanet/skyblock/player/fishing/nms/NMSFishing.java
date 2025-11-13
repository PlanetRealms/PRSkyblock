package gg.mylittleplanet.skyblock.player.fishing.nms;

import lombok.experimental.UtilityClass;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.bukkit.craftbukkit.entity.CraftFishHook;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@UtilityClass
public class NMSFishing {

    public static @NotNull List<@NotNull ItemStack> getDrops(@NotNull Player bukkitPlayer,
                                                             @NotNull ItemStack bukkitFishingRod,
                                                             @NotNull FishHook bukkitHook) {
        final net.minecraft.world.entity.player.Player playerOwner = ((CraftPlayer) bukkitPlayer).getHandle();
        final net.minecraft.world.item.ItemStack stack = CraftItemStack.asNMSCopy(bukkitFishingRod);
        final FishingHook fishingHook = ((CraftFishHook) bukkitHook).getHandle();
        final ServerLevel level = (ServerLevel) fishingHook.level();

        int fishingLuckBonus = EnchantmentHelper.getFishingLuckBonus(level, stack, playerOwner);

        final LootParams lootParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, fishingHook.position())
                .withParameter(LootContextParams.TOOL, stack)
                .withParameter(LootContextParams.THIS_ENTITY, fishingHook)
                .withLuck(fishingLuckBonus + playerOwner.getLuck())
                .create(LootContextParamSets.FISHING);
        final LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING);
        final List<net.minecraft.world.item.ItemStack> randomItems = lootTable.getRandomItems(lootParams);
        return randomItems.stream()
                .map(CraftItemStack::asBukkitCopy)
                .toList();
    }
}