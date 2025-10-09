package gg.mylittleplanet.skyblock.actions.impl.player;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RepairArmorPieceAction extends CustomAction<PlayerActionContext> {
    @Override
    public boolean runAction(@NotNull PlayerActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();

        if (player == null) return false;

        final Set<Material> repairableMaterials = new HashSet<>();

        // Parse valid repairable materials from arguments.
        for (String materialName : args) {
            final Material material = Material.valueOf(materialName.toUpperCase());
            repairableMaterials.add(material);
        }

        // Get the player's equipped armor.
        final ItemStack mostDamagedItem = this.getMostDamagedItem(player, repairableMaterials);

        if (mostDamagedItem != null && mostDamagedItem.getItemMeta() instanceof Damageable damageable) {
            // Repair the most damaged armor piece.
            damageable.setDamage(0); // Reset damage to 0.
            mostDamagedItem.setItemMeta(damageable);
            player.sendMessage("<green>Your " + ItemStackUtils.getDisplayName(mostDamagedItem) + " has been repaired!");
            return true;
        }

        player.sendMessage(ColorUtils.color("<red>No repairable armor found."));
        return false;
    }

    private @Nullable ItemStack getMostDamagedItem(Player player, Set<Material> repairableMaterials) {
        final ItemStack[] armorContents = player.getEquipment().getArmorContents();
        ItemStack mostDamagedItem = null;
        int maxDamage = 0;

        // Find the most damaged piece of armor.
        for (ItemStack item : armorContents) {
            if (item == null
                    || !repairableMaterials.contains(item.getType())
                    || item.getType().getMaxDurability() <= 0
                    || !(item.getItemMeta() instanceof Damageable damageable)
            )
                continue; // Skip null or unrepairable items.

            final int itemDamage = damageable.getDamage();
            if (itemDamage > maxDamage) {
                maxDamage = itemDamage;
                mostDamagedItem = item;
            }
        }
        return mostDamagedItem;
    }

    @Override
    public @NotNull Class<PlayerActionContext> getContextClass() {
        return PlayerActionContext.class;
    }
}
