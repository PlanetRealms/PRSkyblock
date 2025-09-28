package gg.mylittleplanet.skyblock.player.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.ticxo.modelengine.api.model.bone.BoneBehaviorTypes;
import com.ticxo.modelengine.api.model.bone.type.HeldItem;
import gg.mylittleplanet.skyblock.MLPSkyblock;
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

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player, @NotNull PlayerPet pet) {
        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(pet.getTypeConfig().model());

        modeledEntity.addModel(activeModel, true);

        final PlayerPetInstance petInstance = new PlayerPetInstance(mob, player, activeModel, pet);

        PetGoals.removeAllGoals(petInstance);
        PetGoals.registerPetGoals(petInstance);

        activeModel.getAnimationHandler().playAnimation("wave", 0, 0, 1, false);

        player.setSpawnedPet(petInstance);

        Arrays.stream(PetSkinSlot.values()).forEach(slot -> {
            final SelectedPetSkin selectedPetSkin = pet.getSkins().get(slot);
            if (selectedPetSkin != null) {
                final PetSkin petSkin = MLPSkyblock.INSTANCE.getPetSkinManager().get(selectedPetSkin.skinId());
                if (petSkin == null) return;

                final PetSkinItem petSkinItem = petSkin.getSkinItem(selectedPetSkin.skinItemId());
                if (petSkinItem == null) return;

                petInstance.setSkin(slot, petSkinItem.getItemStack(petSkin, 1));
            }
            petInstance.setSkin(slot, null);
        });

        return petInstance;
    }


    public void kill() {
        this.mob.remove();
        activeModel.getModeledEntity().destroy();
        player.setSpawnedPet(null);
    }

    public void setSkin(@NotNull PetSkinSlot skin, @Nullable ItemStack skinItem) {
        this.mob.getEquipment().setItem(skin.getEquipmentSlot(), skinItem);

        final HeldItem.ItemStackSupplier provider = new HeldItem.EquipmentSupplier(this.mob, skin.getEquipmentSlot());

        this.activeModel.getBone(skin.getBoneName())
                .flatMap(bone -> bone.getBoneBehavior(BoneBehaviorTypes.ITEM))
                .ifPresentOrElse(heldItem -> {
                    System.out.println("PROVIDER SET FOR " + skin.name() + " - " + (skinItem != null ? skinItem.getType().name() : "null"));
                    heldItem.setItemProvider(provider);
                }, () -> System.out.println("NOT PRESENT FOR " + skin.name() + " - " + (skinItem != null ? skinItem.getType().name() : "null")));

        for (PetSkinSlot slot : PetSkinSlot.values()) {
            System.out.println("EQUIPMENT = " + slot.name() + " - " + this.mob.getEquipment().getItem(slot.getEquipmentSlot()));
        }
    }
}
