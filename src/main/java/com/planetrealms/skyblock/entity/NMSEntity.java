package com.planetrealms.skyblock.entity;

import lombok.experimental.UtilityClass;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Location;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@UtilityClass
public class NMSEntity {

    public static int getExpToDrop(@NotNull LivingEntity bukkitEntity, @Nullable Entity bukkitKiller) {
        final var killer = bukkitKiller == null ? null : ((CraftEntity) bukkitKiller).getHandle();
        final var entity = ((CraftLivingEntity) bukkitEntity).getHandle();
        return entity.getExperienceReward(((ServerLevel) entity.level()), killer);
    }


    public static @NotNull List<@NotNull ItemStack> getDrops(@NotNull LivingEntity bukkitEntity,
                                                             @NotNull DamageSource bukkitDamageSource) {
        final net.minecraft.world.damagesource.DamageSource damageSource = buildFromBukkit(
                bukkitDamageSource.getDamageType(),
                bukkitDamageSource.getCausingEntity(),
                bukkitDamageSource.getDirectEntity(),
                bukkitDamageSource.getDamageLocation()
        );

        final net.minecraft.world.entity.LivingEntity entity = ((CraftLivingEntity) bukkitEntity).getHandle();
        final ServerLevel level = (ServerLevel) entity.level();

        final List<ItemStack> drops = new ArrayList<>();

        final Optional<ResourceKey<LootTable>> lootTable = entity.getLootTable();
        if (lootTable.isPresent()) {
            final LootTable lootTable1 = level.getServer().reloadableRegistries().getLootTable(lootTable.get());
            LootParams.Builder builder = new LootParams.Builder(level)
                    .withParameter(LootContextParams.THIS_ENTITY, entity)
                    .withParameter(LootContextParams.ORIGIN, entity.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());

            final boolean playerKill = entity.getLastHurtMobTimestamp() > 0;
            if (playerKill && entity.lastHurtByPlayer != null) {
                builder = builder
                        .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, entity.getLastHurtByPlayer())
                        .withLuck(entity.getLastHurtByPlayer().getLuck());
            }

            final LootParams lootParams = builder.create(LootContextParamSets.ENTITY);

            lootTable1.getRandomItems(
                    lootParams,
                    entity.getLootTableSeed(),
                    stack -> drops.add(CraftItemStack.asBukkitCopy(stack))
            );
        }

        return drops;
    }

    private net.minecraft.world.damagesource.DamageSource buildFromBukkit(org.bukkit.damage.DamageType damageType,
                                                                          Entity causingEntity,
                                                                          Entity directEntity,
                                                                          Location damageLocation) {
        final Holder<DamageType> holderDamageType = CraftDamageType.bukkitToMinecraftHolder(damageType);
        net.minecraft.world.entity.Entity nmsCausingEntity = null;
        if (causingEntity instanceof CraftEntity craftCausingEntity)
            nmsCausingEntity = craftCausingEntity.getHandle();

        net.minecraft.world.entity.Entity nmsDirectEntity = null;
        if (directEntity instanceof CraftEntity craftDirectEntity)
            nmsDirectEntity = craftDirectEntity.getHandle();

        final Vec3 sourcePos = damageLocation == null ? null : CraftLocation.toVec3(damageLocation);
        return new net.minecraft.world.damagesource.DamageSource(holderDamageType, nmsDirectEntity, nmsCausingEntity, sourcePos);
    }
}
