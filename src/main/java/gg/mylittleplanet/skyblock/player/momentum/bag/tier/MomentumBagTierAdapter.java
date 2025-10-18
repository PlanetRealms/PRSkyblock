package gg.mylittleplanet.skyblock.player.momentum.bag.tier;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.player.momentum.bag.reward.MomentumBagReward;

import java.lang.reflect.Type;
import java.util.*;

@MLPJsonAdapter(MomentumBagTier.class)
public class MomentumBagTierAdapter implements JsonDeserializer<MomentumBagTier> {

    private final Type rewardType = new TypeToken<Set<MomentumBagReward>>() {
    }.getType();

    @Override
    public MomentumBagTier deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int itemsToGive = jsonObject.get("itemsToGive").getAsInt();
        final Set<MomentumBagReward> rewards = ctx.deserialize(jsonObject.get("rewards"), this.rewardType);

        return new MomentumBagTier(itemsToGive, rewards);
    }
}
