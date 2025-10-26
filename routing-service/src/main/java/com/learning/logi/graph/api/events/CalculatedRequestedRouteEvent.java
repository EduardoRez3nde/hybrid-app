package com.learning.logi.graph.api.events;

import com.learning.logi.graph.api.dto.LocationDTO;

import java.time.Instant;
import java.util.List;

public record CalculatedRequestedRouteEvent(
        String rideId,
        String passengerId,
        List<LocationDTO> routePoints,
        Double totalCost,
        Instant occurredAt
) implements DomainEvent {

    public static CalculatedRequestedRouteEvent from(
            final String rideId,
            final String passengerId,
            final List<LocationDTO> routes,
            final double totalCost
    ) {
        return new CalculatedRequestedRouteEvent(
                rideId,
                passengerId,
                routes,
                totalCost,
                Instant.now()
        );
    }

    @Override
    public String getAggregateId() {
        return rideId;
    }

    @Override
    public Instant getOccurredAt() {
        return occurredAt;
    }
}
