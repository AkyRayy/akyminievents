package ru.akydevv.service;

import ru.akydevv.domain.ActiveMiniEvent;
import ru.akydevv.domain.CompletedMiniEvent;
import ru.akydevv.domain.StartReason;

/* made by @akydevv1 */
public interface MiniEventAnnouncementService {
    void announceStart(ActiveMiniEvent event, StartReason reason);

    void announceFinish(CompletedMiniEvent completedEvent);
}
