package gg.mylittleplanet.skyblock.ability;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecution;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbility;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutor;
import org.jetbrains.annotations.NotNull;

public abstract class AbilityRegistry<E extends AbilityExecution> {
    public final AbilitiesHandler<KillStackedAbility, KillStackedAbilityExecutionContext, E> KILL_STACKED = this.createExecutor(new KillStackedAbilityExecutor());
    public final AbilitiesHandler<GridMineAbility, GridMineAbilityExecutionContext, E> GRID_MINE = this.createExecutor(new GridMineAbilityExecutor());
    public final AbilitiesHandler<CustomActionAbility, CustomActionAbilityExecutionContext, E> CUSTOM_ACTION = this.createExecutor(new CustomActionAbilityExecutor());
    public final AbilitiesHandler<AttributeAbility, AttributeAbilityExecutionContext, E> ATTRIBUTE = this.createExecutor(new AttributeAbilityExecutor());
    public final AbilitiesHandler<CustomAttributeAbility, CustomAttributeAbilityExecutionContext, E> CUSTOM_ATTRIBUTE = this.createExecutor(new CustomAttributeAbilityExecutor());
    public final AbilitiesHandler<PotionAbility, PotionAbilityExecutionContext, E> POTION = this.createExecutor(new PotionAbilityExecutor());
    public final AbilitiesHandler<MultiMineAbility, MultiMineAbilityExecutionContext, E> MULTI_MINE = this.createExecutor(new MultiMineAbilityExecutor());
    public final AbilitiesHandler<SmeltAbility, SmeltAbilityExecutionContext, E> SMELT = this.createExecutor(new SmeltAbilityExecutor());
    public final AbilitiesHandler<DropToInvAbility, DropToInvAbilityExecutionContext, E> DROP_TO_INV = this.createExecutor(new DropToInvAbilityExecutor());
    public final AbilitiesHandler<MultiLootAbility, MultiLootAbilityExecutionContext, E> MULTI_LOOT = this.createExecutor(new MultiLootAbilityExecutor());
    public final AbilitiesHandler<CancelDamageAbility, CancelDamageAbilityExecutionContext, E> CANCEL_DAMAGE = this.createExecutor(new CancelDamageAbilityExecutor());

    public abstract <
            T extends Ability,
            C extends AbilityExecutionContext<T>,
            H extends AbilityExecutor<T, C>
            > @NotNull AbilitiesHandler<T, C, E> createExecutor(@NotNull H handler);
}
