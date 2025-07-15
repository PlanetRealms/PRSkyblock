package gg.mylittleplanet.skyblock.message_queue;

import org.jetbrains.annotations.NotNull;

public class TestEventExtend extends TestEvent {
    private final long timestamp;

    public TestEventExtend(@NotNull String message, long timestamp) {
        super(message);
        this.timestamp = timestamp;
    }
}
