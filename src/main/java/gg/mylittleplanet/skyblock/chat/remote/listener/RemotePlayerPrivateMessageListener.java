package gg.mylittleplanet.skyblock.chat.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.chat.remote.event.RemotePlayerPrivateMessageEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlayerPrivateMessageEvent.class)
public class RemotePlayerPrivateMessageListener implements EventSubscriber<RemotePlayerPrivateMessageEvent> {

    @Override
    public void onEvent(@NotNull RemotePlayerPrivateMessageEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                MLPSkyblock.INSTANCE.getChatManager().receiveMessage(event)
        ));
    }
}
