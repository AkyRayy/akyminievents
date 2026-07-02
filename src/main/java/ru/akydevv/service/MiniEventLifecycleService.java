package ru.akydevv.service;

import ru.akydevv.domain.EventStartResult;
import ru.akydevv.domain.EventType;
import ru.akydevv.domain.FinishReason;
import ru.akydevv.domain.StartReason;

/* made by @akydevv1 */
public interface MiniEventLifecycleService {
    EventStartResult startEvent(EventType type, StartReason reason);

    EventStartResult startRandomEvent(StartReason reason);

    boolean finishCurrentEvent(FinishReason reason);

    void shutdown();
}
