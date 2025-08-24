package gg.mylittleplanet.skyblock.pet.entity.goal.impl;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import com.ticxo.modelengine.api.animation.BlueprintAnimation;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.pet.PlayerPetInstance;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Mob;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;

public class PetIdleGoal implements Goal<@NotNull Mob> {
    private final @NotNull PlayerPetInstance petInstance;
    private final @NotNull AnimationHandler animationHandler;

    public PetIdleGoal(@NotNull PlayerPetInstance petInstance) {
        this.petInstance = petInstance;
        this.animationHandler = petInstance.getActiveModel().getAnimationHandler();
    }

    @Override
    public boolean shouldActivate() {
        // Always activate if owner is online and no other goals are active
        // This is the lowest priority goal, so it only runs when nothing else is happening
        return petInstance.getPlayer().getOnlinePlayer() != null;
    }

    @Override
    public void start() {
        animationHandler.playAnimation("idle", 0, 0, 1, false).setForceLoopMode(BlueprintAnimation.LoopMode.LOOP);
    }

    @Override
    public void tick() {
        // Just maintain idle state - no special behavior needed
    }

    @Override
    public void stop() {
        animationHandler.stopAnimation("idle");
    }

    @Override
    public boolean shouldStayActive() {
        return this.shouldActivate();
    }

    @Override
    public @NotNull GoalKey<@NotNull Mob> getKey() {
        return GoalKey.of(Mob.class, new NamespacedKey(MLPSkyblock.INSTANCE, "pet_idle_goal"));
    }

    @Override
    public @NotNull EnumSet<GoalType> getTypes() {
        return EnumSet.noneOf(GoalType.class); // Doesn't interfere with any other goals
    }
}