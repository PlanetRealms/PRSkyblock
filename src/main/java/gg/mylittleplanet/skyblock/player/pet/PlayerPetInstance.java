package gg.mylittleplanet.skyblock.player.pet;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.ticxo.modelengine.api.model.bone.BoneBehaviorTypes;
import com.ticxo.modelengine.api.model.bone.type.HeldItem;
import com.ticxo.modelengine.api.model.bone.type.NameTag;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityApplier;
import gg.mylittleplanet.skyblock.player.pet.entity.PetEntity;
import gg.mylittleplanet.skyblock.player.pet.entity.goal.PetGoals;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.PetSkinManager;
import gg.mylittleplanet.skyblock.player.pet.skin.SelectedPetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.entity.Mob;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.player.pet.PetUtils.handleInvalidSkin;
import static gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities.REGISTRY;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class PlayerPetInstance {
    private Mob mob;
    private final @NotNull MLPPlayer player;
    private ActiveModel activeModel;
    private final @NotNull PlayerPet playerPet;
    private int index;
    private PetAbilityApplier abilityApplier;

    public PlayerPetInstance(Mob mob, @NotNull MLPPlayer player, ActiveModel activeModel, @NotNull PlayerPet playerPet, int index) {
        this.mob = mob;
        this.player = player;
        this.activeModel = activeModel;
        this.playerPet = playerPet;
        this.index = index;
        this.abilityApplier = new PetAbilityApplier(player, REGISTRY, this);
    }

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

    public @NotNull Map<@NotNull PetSkinSlot, @Nullable PetSkinItem> getEquippedSkinItems() {
        final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();
        final Map<@NotNull PetSkinSlot, @Nullable PetSkinItem> equippedSkinItems = new HashMap<>();

        Arrays.stream(PetSkinSlot.values())
                .forEach(slot -> {
                    final var selectedSkin = this.playerPet.getSkins().get(slot);
                    if (selectedSkin == null) {
                        equippedSkinItems.put(slot, null);
                        return;
                    }

                    final PetSkin petSkin = petSkinManager.get(selectedSkin.skinId());
                    if (petSkin == null) {
                        equippedSkinItems.put(slot, null);
                        handleInvalidSkin(slot, playerPet, player);
                        return;
                    }

                    final PetSkinItem skinItem = petSkin.getSkinItem(selectedSkin.skinItemId());
                    if (skinItem == null) {
                        equippedSkinItems.put(slot, null);
                        handleInvalidSkin(slot, playerPet, player);
                        return;
                    }
                    equippedSkinItems.put(slot, skinItem);
                });

        return equippedSkinItems;
    }

    public void applyEquippedSkins() {
        this.getPlayerPet().getSkins().forEach(this::setSkin);
    }

    public void removeMob() {
        this.mob.remove();
        activeModel.getModeledEntity().destroy();
        ModelEngineMob.unregisterEntity(this.mob);
        this.mob = null;
        this.activeModel = null;
        player.setSpawnedPet(null);
        abilityApplier.unApplyOnEquipAbilities();
    }

    public void spawn() {
        if (this.mob != null && !this.mob.isDead())
            this.removeMob();

        final Mob mob = PetEntity.spawnNew(player.getOnlinePlayer());

        final ModeledEntity modeledEntity = ModelEngineAPI.createModeledEntity(mob);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(playerPet.getTypeConfig().model());

        modeledEntity.addModel(activeModel, true);

        activeModel.getBone(this.playerPet.getTypeConfig().nametagBone()).ifPresent(bone ->
                bone.getBoneBehavior(BoneBehaviorTypes.NAMETAG).ifPresent(nametag -> {
                    nametag.setString(ColorUtils.toColoredLegacy(this.playerPet.getTypeConfig().getDisplayName()));
                    nametag.setVisible(true);
                }));

        this.mob = mob;
        this.activeModel = activeModel;

        this.applyEquippedSkins();

        PetGoals.removeAllGoals(this);
        PetGoals.registerPetGoals(this);

        player.setSpawnedPet(this);
        player.setSpawnedPetSlot(index);

        abilityApplier.applyOnEquipAbilities(PetAbilityApplier.Source.PET);
    }

    public void kill() {
        this.removeMob();
        player.setSpawnedPetSlot(-1);
    }

    private @Nullable PetSkinItem getSkinItem(@NotNull PetSkinSlot skin, @Nullable SelectedPetSkin selectedPetSkin) {
        final PetSkinManager petSkinManager = INSTANCE.getPetSkinManager();
        final PetSkinItem skinItem;
        if (selectedPetSkin == null) {
            skinItem = null;
        } else {
            final PetSkin petSkin = petSkinManager.get(selectedPetSkin.skinId());
            if (petSkin == null) {
                handleInvalidSkin(skin, playerPet, player);
                return null;
            }

            skinItem = petSkin.getSkinItem(selectedPetSkin.skinItemId());
            if (skinItem == null) {
                handleInvalidSkin(skin, playerPet, player);
                return null;
            }
        }
        return skinItem;
    }

    public void setSkin(@NotNull PetSkinSlot skin, @Nullable SelectedPetSkin selectedPetSkin) {
        final PetSkinItem skinItem = this.getSkinItem(skin, selectedPetSkin);

        if (skinItem == null) {
            final SelectedPetSkin skinOnSlot = playerPet.getSkins().remove(skin);
            final PetSkinItem removedSkinItem = this.getSkinItem(skin, skinOnSlot);
            if (removedSkinItem != null)
                abilityApplier.unApplyOnEquipAbilities();
        } else {
            playerPet.getSkins().put(skin, selectedPetSkin);
            abilityApplier.applyOnEquipAbilities(PetAbilityApplier.Source.PET_SKIN);
        }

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
