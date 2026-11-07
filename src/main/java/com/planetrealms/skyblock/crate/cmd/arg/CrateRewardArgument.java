package com.planetrealms.skyblock.crate.cmd.arg;

import com.planetrealms.commandapi.arguments.ArgumentSuggestions;
import com.planetrealms.commandapi.arguments.CustomArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateReward;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

@NotNullByDefault
public class CrateRewardArgument extends CustomArgument<CrateReward, String> {

    public CrateRewardArgument() {
        super(
                new StringArgument("reward"),
                info -> {
                    final CrateConfig crate = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
                    assert crate != null;

                    final String rewardId = info.input();
                    final CrateReward reward = crate.getReward(rewardId);
                    if (reward == null)
                        throw CustomArgumentException.fromAdventureComponent(
                                ColorUtils.color("<red>Unknown reward: " + rewardId)
                        );

                    return reward;
                }
        );

        this.replaceSuggestions(
                ArgumentSuggestions.stringCollection(info -> {
                    final CrateConfig crate = info.previousArgs().getUnchecked(info.previousArgs().count() - 1);
                    if (crate == null) return List.of();

                    return crate.getAllRewards().stream()
                            .map(CrateReward::getId)
                            .toList();
                })
        );
    }
}
