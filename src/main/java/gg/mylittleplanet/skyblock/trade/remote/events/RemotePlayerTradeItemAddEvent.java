package gg.mylittleplanet.skyblock.trade.remote.events;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when an item is added from a remote server.
 * This event is used to notify the remote server that an item was added from a remote server in a trade.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeItemAddEvent extends RemoteEvent {
    private final @NotNull UUID targetId;

    @JsonAdapter(ItemStackAdapter.class)
    private final @NotNull ItemStack itemStack;
}
