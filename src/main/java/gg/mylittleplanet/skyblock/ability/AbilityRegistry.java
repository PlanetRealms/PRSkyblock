package gg.mylittleplanet.skyblock.ability;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecution;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.execution.AbilitiesHandler;
import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.attribute.AttributeAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.block_convert.BlockConvertAbility;
import gg.mylittleplanet.skyblock.ability.impl.block_convert.BlockConvertAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.block_convert.BlockConvertAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbility;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.crop_trampling.CropTramplingAbility;
import gg.mylittleplanet.skyblock.ability.impl.crop_trampling.CropTramplingAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.crop_trampling.CropTramplingAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_action.CustomActionAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbility;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.custom_attribute.CustomAttributeAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.drop_head.DropHeadAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_head.DropHeadAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_head.DropHeadAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.drop_to_inv.DropToInvAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.grid_mine.GridMineAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbility;
import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.grinding_action.GrindingActionAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbility;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.hold.HoldAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbility;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.kill_stacked.KillStackedAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.lava_fishing.LavaFishingAbility;
import gg.mylittleplanet.skyblock.ability.impl.lava_fishing.LavaFishingAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.lava_fishing.LavaFishingAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_loot.MultiLootAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbility;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.multi_mine.MultiMineAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.place.ReplantAbility;
import gg.mylittleplanet.skyblock.ability.impl.place.ReplantAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.place.ReplantAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.no_hunger.NoHungerAbility;
import gg.mylittleplanet.skyblock.ability.impl.no_hunger.NoHungerAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.no_hunger.NoHungerAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbility;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.potion.PotionAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbility;
import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbilityExecutor;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutionContext;
import gg.mylittleplanet.skyblock.ability.impl.smelt.SmeltAbilityExecutor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Registry for various ability executors. Each executor is responsible for handling a specific type of ability.
 * This registry should be extended to provide concrete implementations for the ability handlers.
 * The reason for using this and not one shared registry is to allow different handlers to manage the same set of abilities.
 * More abilities can be added as needed by defining new handlers and adding them to this registry.
 *
 * @param <E> The type of AbilityExecution used in the handlers.
 */
@RequiredArgsConstructor
public abstract class AbilityRegistry<E extends AbilityExecution> {
    public final AbilitiesHandler<KillStackedAbility, KillStackedAbilityExecutionContext, E> KILL_STACKED = this.createHandler(new KillStackedAbilityExecutor());
    public final AbilitiesHandler<GridMineAbility, GridMineAbilityExecutionContext, E> GRID_MINE = this.createHandler(new GridMineAbilityExecutor());
    public final AbilitiesHandler<CustomActionAbility, CustomActionAbilityExecutionContext, E> CUSTOM_ACTION = this.createHandler(new CustomActionAbilityExecutor());
    public final AbilitiesHandler<AttributeAbility, AttributeAbilityExecutionContext, E> ATTRIBUTE = this.createHandler(new AttributeAbilityExecutor());
    public final AbilitiesHandler<CustomAttributeAbility, CustomAttributeAbilityExecutionContext, E> CUSTOM_ATTRIBUTE = this.createHandler(new CustomAttributeAbilityExecutor());
    public final AbilitiesHandler<PotionAbility, PotionAbilityExecutionContext, E> POTION = this.createHandler(new PotionAbilityExecutor());
    public final AbilitiesHandler<MultiMineAbility, MultiMineAbilityExecutionContext, E> MULTI_MINE = this.createHandler(new MultiMineAbilityExecutor());
    public final AbilitiesHandler<SmeltAbility, SmeltAbilityExecutionContext, E> SMELT = this.createHandler(new SmeltAbilityExecutor());
    public final AbilitiesHandler<DropToInvAbility, DropToInvAbilityExecutionContext, E> DROP_TO_INV = this.createHandler(new DropToInvAbilityExecutor());
    public final AbilitiesHandler<MultiLootAbility, MultiLootAbilityExecutionContext, E> MULTI_LOOT = this.createHandler(new MultiLootAbilityExecutor());
    public final AbilitiesHandler<CancelDamageAbility, CancelDamageAbilityExecutionContext, E> CANCEL_DAMAGE = this.createHandler(new CancelDamageAbilityExecutor());
    public final AbilitiesHandler<ReplantAbility, ReplantAbilityExecutionContext, E> REPLANT = this.createHandler(new ReplantAbilityExecutor());
    public final AbilitiesHandler<HoldAbility, HoldAbilityExecutionContext, E> HOLD = this.createHandler(new HoldAbilityExecutor());
    public final AbilitiesHandler<NoHungerAbility, NoHungerAbilityExecutionContext, E> NO_HUNGER = this.createHandler(new NoHungerAbilityExecutor());
    public final AbilitiesHandler<CropTramplingAbility, CropTramplingAbilityExecutionContext, E> CROP_TRAMPLING = this.createHandler(new CropTramplingAbilityExecutor());
    public final AbilitiesHandler<DropHeadAbility, DropHeadAbilityExecutionContext, E> DROP_HEAD = this.createHandler(new DropHeadAbilityExecutor());
    public final AbilitiesHandler<BlockConvertAbility, BlockConvertAbilityExecutionContext, E> BLOCK_CONVERT = this.createHandler(new BlockConvertAbilityExecutor());
    public final AbilitiesHandler<GrindingActionAbility, GrindingActionAbilityExecutionContext, E> GRINDING_ACTION = this.createHandler(new GrindingActionAbilityExecutor());
    public final AbilitiesHandler<SellBoostAbility, SellBoostAbilityExecutionContext, E> SELL_BOOST = this.createHandler(new SellBoostAbilityExecutor());
    public final AbilitiesHandler<LavaFishingAbility, LavaFishingAbilityExecutionContext, E> LAVA_FISHING = this.createHandler(new LavaFishingAbilityExecutor());

    @Getter
    private final @NotNull String registryId;

    public abstract <
            T extends Ability,
            C extends AbilityExecutionContext<T>,
            H extends AbilityExecutor<T, C>
            > @NotNull AbilitiesHandler<T, C, E> createHandler(@NotNull H handler);
}
