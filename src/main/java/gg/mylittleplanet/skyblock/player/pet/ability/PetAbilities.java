package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbility;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityHandler;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityHandler;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PetAbilities {
    public static final PetAbilityExecutor<KillStackedAbility, KillStackedAbilityContext> KILL_STACKED = new PetAbilityExecutor<>(new KillStackedAbilityHandler());
    public static final PetAbilityExecutor<GridMineAbility, GridMineAbilityContext> GRID_MINE = new PetAbilityExecutor<>(new GridMineAbilityHandler());
    public static final PetAbilityExecutor<CustomActionAbility, CustomActionAbilityContext> CUSTOM_ACTION = new PetAbilityExecutor<>(new CustomActionAbilityHandler());
    public static final PetAbilityExecutor<AttributeAbility, AttributeAbilityContext> ATTRIBUTE = new PetAbilityExecutor<>(new AttributeAbilityHandler());
    public static final PetAbilityExecutor<CustomAttributeAbility, CustomAttributeAbilityContext> CUSTOM_ATTRIBUTE = new PetAbilityExecutor<>(new CustomAttributeAbilityHandler());
    public static final PetAbilityExecutor<PotionAbility, PotionAbilityContext> POTION = new PetAbilityExecutor<>(new PotionAbilityHandler());
    public static final PetAbilityExecutor<MultiMineAbility, MultiMineAbilityContext> MULTI_MINE = new PetAbilityExecutor<>(new MultiMineAbilityHandler());
    public static final PetAbilityExecutor<SmeltAbility, SmeltAbilityContext> SMELT = new PetAbilityExecutor<>(new SmeltAbilityHandler());
    public static final PetAbilityExecutor<DropToInvAbility, DropToInvAbilityContext> DROP_TO_INV = new PetAbilityExecutor<>(new DropToInvAbilityHandler());
    public static final PetAbilityExecutor<MultiLootAbility, MultiLootAbilityContext> MULTI_LOOT = new PetAbilityExecutor<>(new MultiLootAbilityHandler());
    public static final PetAbilityExecutor<CancelDamageAbility, CancelDamageAbilityContext> CANCEL_DAMAGE = new PetAbilityExecutor<>(new CancelDamageAbilityHandler());
}
