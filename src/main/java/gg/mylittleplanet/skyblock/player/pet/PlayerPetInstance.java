package gg.mylittleplanet.skyblock.player.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.ticxo.modelengine.api.model.bone.BoneBehaviorTypes;
import com.ticxo.modelengine.api.model.bone.type.HeldItem;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    private Mob mob;
    private final @NotNull MLPPlayer player;
    private ActiveModel activeModel;
    private final @NotNull PlayerPet playerPet;
    private int index;

    public static @NotNull PlayerPetInstance newInstance(@NotNull MLPPlayer player,
                                                         @NotNull PlayerPet pet,
                                                         int index,
                                                         boolean wave) {
        final PlayerPetInstance petInstance = new PlayerPetInstance(null, player, null, pet, index);
        petInstance.spawn();
        player.setSpawnedPetSlot(index);

        if (wave)
            petInstance.getActiveModel().getAnimationHandler().playAnimation("wave", 0, 0, 1, false);

        return petInstance;
    }

    public void applyEquippedSkins() {
        Arrays.stream(PetSkinSlot.values()).forEach(slot -> {
            final SelectedPetSkin selectedPetSkin = this.playerPet.getSkins().get(slot);

            if (selectedPetSkin != null) {
                final PetSkin petSkin = INSTANCE.getPetSkinManager().get(selectedPetSkin.skinId());
                if (petSkin == null) {
                    this.handleAboutRemovedSkin(slot);
                    return;
                }

                final PetSkinItem petSkinItem = petSkin.getSkinItem(selectedPetSkin.skinItemId());
                if (petSkinItem == null) {
                    this.handleAboutRemovedSkin(slot);
                    return;
                }

                this.setSkin(slot, petSkinItem);
                return;
            }

            this.setSkin(slot, null);
        });
    }

    private void handleAboutRemovedSkin(PetSkinSlot slot) {
        this.playerPet.getSkins().remove(slot);

        final Player bukkitPlayer = player.getOnlinePlayer();
        bukkitPlayer.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_PET_SKIN_INVALID_REMOVE_ITEM.get()
        ));
        INSTANCE.getSounds().get("player-pet-skin-invalid-remove-item").play(bukkitPlayer);
    }

    public void removeMob() {
        this.mob.remove();
        activeModel.getModeledEntity().destroy();
        ModelEngineMob.unregisterEntity(this.mob);
        this.mob = null;
        this.activeModel = null;
        player.setSpawnedPet(null);
    }

    public void spawn() {
        if (this.mob != null && !this.mob.isDead())
            this.removeMob();

        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(playerPet.getTypeConfig().model());

        modeledEntity.addModel(activeModel, true);

        this.mob = mob;
        this.activeModel = activeModel;

        this.applyEquippedSkins();

        PetGoals.removeAllGoals(this);
        PetGoals.registerPetGoals(this);

        player.setSpawnedPet(this);
        player.setSpawnedPetSlot(index);
    }

    public void kill() {
        this.removeMob();
        player.setSpawnedPetSlot(-1);
    }

    public void setSkin(@NotNull PetSkinSlot skin, @Nullable PetSkinItem skinItem) {
        for (String boneName : skin.getBoneNames()) {
            this.activeModel.getBone(boneName)
                    .flatMap(bone -> bone.getBoneBehavior(BoneBehaviorTypes.ITEM))
                    .ifPresent(heldItem -> {
                        final HeldItem.ItemStackSupplier provider = new HeldItem.StaticItemStackSupplier(
                                skinItem == null
                                        ? new ItemStack(org.bukkit.Material.AIR)
                                        : skinItem.items().containsKey(boneName)
                                        ? skinItem.items().get(boneName).build()
                                        : new ItemStack(org.bukkit.Material.AIR)
                        );

                        heldItem.setItemProvider(provider);
                    });
        }
    }
}
