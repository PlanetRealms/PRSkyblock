package gg.mylittleplanet.skyblock.player.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.ticxo.modelengine.api.model.bone.BoneBehaviorTypes;
import com.ticxo.modelengine.api.model.bone.type.HeldItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Mob;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    private final @NotNull Mob mob;
    private final @NotNull MLPPlayer player;
    private final @NotNull ActiveModel activeModel;
    private final @NotNull PlayerPet playerPet;

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player,
                                                         @NotNull PlayerPet pet,
                                                         int index,
                                                         boolean wave) {
        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(pet.getTypeConfig().model());

        modeledEntity.addModel(activeModel, true);

        final PlayerPetInstance petInstance = new PlayerPetInstance(mob, player, activeModel, pet);
        petInstance.applyEquippedSkins();

        PetGoals.removeAllGoals(petInstance);
        PetGoals.registerPetGoals(petInstance);

        if (wave)
            activeModel.getAnimationHandler().playAnimation("wave", 0, 0, 1, false);

        player.setSpawnedPet(petInstance);
        player.setSpawnedPetSlot(index);

        return petInstance;
    }

    public void applyEquippedSkins() {
        Arrays.stream(PetSkinSlot.values()).forEach(slot -> {
            final SelectedPetSkin selectedPetSkin = this.playerPet.getSkins().get(slot);
            System.out.println("SELECTED SKIN = " + selectedPetSkin);

            if (selectedPetSkin != null) {
                final PetSkin petSkin = MLPSkyblock.INSTANCE.getPetSkinManager().get(selectedPetSkin.skinId());
                if (petSkin == null) return;

                final PetSkinItem petSkinItem = petSkin.getSkinItem(selectedPetSkin.skinItemId());
                if (petSkinItem == null) return;

                System.out.println("SET APPLIED SKIN " + petSkin.id() + " - " + petSkinItem.id() + " TO " + slot.name());
                this.setSkin(slot, petSkinItem);
                return;
            }

            System.out.println("SET EMPTY SKIN TO " + slot.name());
            this.setSkin(slot, null);
        });
    }

    public void removeMob() {
        this.mob.remove();
        activeModel.getModeledEntity().destroy();
        ModelEngineMob.unregisterEntity(this.mob);
        player.setSpawnedPet(null);
    }

    public void kill() {
        this.removeMob();
        player.setSpawnedPetSlot(-1);
    }

    public void setSkin(@NotNull PetSkinSlot skin, @Nullable PetSkinItem skinItem) {
        for (String boneName : skin.getBoneNames()) {
            this.activeModel.getBone(boneName)
                    .flatMap(bone -> bone.getBoneBehavior(BoneBehaviorTypes.ITEM))
                    .ifPresentOrElse(heldItem -> {
                        final HeldItem.ItemStackSupplier provider = new HeldItem.StaticItemStackSupplier(
                                skinItem == null
                                        ? new ItemStack(org.bukkit.Material.AIR)
                                        : skinItem.items().containsKey(boneName)
                                        ? skinItem.items().get(boneName).build()
                                        : new ItemStack(org.bukkit.Material.AIR)
                        );

                        System.out.println("PROVIDER SET FOR " + skin.name() + " - " + boneName);
                        heldItem.setItemProvider(provider);
                    }, () -> System.out.println("NOT PRESENT FOR " + skin.name() + " - " + boneName));
        }
    }
}
