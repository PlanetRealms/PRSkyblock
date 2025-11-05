package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.FurnaceRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class SmeltAbilityHandler extends PetSkinAbilityHandler<SmeltAbility, SmeltAbilityContext> {
    private static final @NotNull Map<@NotNull Material, @NotNull ItemStack> SMELT_MAP = new HashMap<>();

    static {
        Bukkit.recipeIterator().forEachRemaining(recipe -> {
            if (!(recipe instanceof FurnaceRecipe furnaceRecipe)) return;

            if (furnaceRecipe.getInputChoice() instanceof RecipeChoice.MaterialChoice materialChoice) {
                for (Material inputMaterial : materialChoice.getChoices())
                    SMELT_MAP.put(inputMaterial, furnaceRecipe.getResult().clone());
            }
        });
    }

    @Override
    public void apply(@NotNull SmeltAbility ability, @NotNull SmeltAbilityContext context) {
        for (ItemStack originalDrop : context.getOriginalDrops()) {
           ItemStack smeltedDrop = SMELT_MAP.get(originalDrop.getType());
            if (smeltedDrop != null) {
                smeltedDrop = smeltedDrop.clone();
                smeltedDrop.setAmount(originalDrop.getAmount());
            }
            context.getProcessedDrops().add(smeltedDrop != null ? smeltedDrop : originalDrop);
        }
    }

    @Override
    public boolean isComparable() {
        return false;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }

    @Override
    public boolean isCorrectType(@NotNull SmeltAbilityContext context, @NotNull SmeltAbility ability) {
        return ability.getDropType() == context.getDropType();
    }
}