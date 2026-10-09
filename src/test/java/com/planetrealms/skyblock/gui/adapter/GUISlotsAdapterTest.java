package com.planetrealms.skyblock.gui.adapter;

import com.google.gson.Gson;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class GUISlotsAdapterTest {

    private final Gson gson = new Gson();

    @Test
    void readsLegacyNumericSlot() {
        final Config config = this.gson.fromJson("{\"slot\": 12}", Config.class);
        assertArrayEquals(new int[]{12}, config.slots());
    }

    @Test
    void readsMultipleSlotsInOrder() {
        final Config config = this.gson.fromJson("{\"slot\": [12, 13, 20]}", Config.class);
        assertArrayEquals(new int[]{12, 13, 20}, config.slots());
    }

    @Test
    void readsPluralSlotAlias() {
        final Config config = this.gson.fromJson("{\"slots\": [12, 13]}", Config.class);
        assertArrayEquals(new int[]{12, 13}, config.slots());
    }

    private record Config(
            @SerializedName(value = "slot", alternate = {"slots"})
            @JsonAdapter(GUISlotsAdapter.class)
            int[] slots
    ) {
    }
}
