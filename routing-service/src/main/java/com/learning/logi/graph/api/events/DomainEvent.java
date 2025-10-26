package com.learning.logi.graph.api.events;

import java.time.Instant;

public interface DomainEvent {

    String getAggregateId();

    Instant getOccurredAt();
}