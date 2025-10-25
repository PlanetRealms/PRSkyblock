package gg.mylittleplanet.skyblock.player.pet.skin.ability;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.attribute.AttributeAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action.CustomActionAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.potion.PotionAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv.BlockDropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv.BlockDropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.block_drop_to_inv.BlockDropToInvAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv.EntityDropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv.EntityDropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.entity_drop_to_inv.EntityDropToInvAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_attribute.CustomAttributeAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.kill_stacked.KillStackedAbilityHandler;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityHandler;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PetSkinAbilities {
    public static final PetSkinAbilityExecutor<KillStackedAbility, KillStackedAbilityContext> KILL_STACKED = new PetSkinAbilityExecutor<>(new KillStackedAbilityHandler());
    public static final PetSkinAbilityExecutor<GridMineAbility, GridMineAbilityContext> GRID_MINE = new PetSkinAbilityExecutor<>(new GridMineAbilityHandler());
    public static final PetSkinAbilityExecutor<CustomActionAbility, CustomActionAbilityContext> CUSTOM_ACTION = new PetSkinAbilityExecutor<>(new CustomActionAbilityHandler());
    public static final PetSkinAbilityExecutor<AttributeAbility, AttributeAbilityContext> ATTRIBUTE = new PetSkinAbilityExecutor<>(new AttributeAbilityHandler());
    public static final PetSkinAbilityExecutor<CustomAttributeAbility, CustomAttributeAbilityContext> CUSTOM_ATTRIBUTE = new PetSkinAbilityExecutor<>(new CustomAttributeAbilityHandler());
    public static final PetSkinAbilityExecutor<PotionAbility, PotionAbilityContext> POTION = new PetSkinAbilityExecutor<>(new PotionAbilityHandler());
    public static final PetSkinAbilityExecutor<MomentumTimeAbility, MomentumTimeAbilityContext> MOMENTUM_TIME = new PetSkinAbilityExecutor<>(new MomentumTimeAbilityHandler());
    public static final PetSkinAbilityExecutor<DoubleOreAbility, DoubleOreAbilityContext> DOUBLE_ORE = new PetSkinAbilityExecutor<>(new DoubleOreAbilityHandler());
    public static final PetSkinAbilityExecutor<SmeltAbility, SmeltAbilityContext> SMELT = new PetSkinAbilityExecutor<>(new SmeltAbilityHandler());
    public static final PetSkinAbilityExecutor<DropToInvAbility, DropToInvAbilityContext> DROP_TO_INV = new PetSkinAbilityExecutor<>(new DropToInvAbilityHandler());
}
