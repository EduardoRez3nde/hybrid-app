package com.learning.logi.graph.api.service;

import com.learning.logi.graph.api.dto.RideRequestedEventDTO;
import com.learning.logi.graph.api.events.CalculatedRequestedRouteEvent;
import com.learning.logi.graph.api.projections.NodeIdInfoProjection;
import com.learning.logi.graph.api.projections.RouteResultProjection;
import com.learning.logi.graph.api.repository.RouteRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteEventProducer routeEventProducer;
    private static final String GDS_GRAPH_NAME = "road-graph";

    public RouteService(
            final RouteRepository routeRepository,
            final RouteEventProducer routeEventProducer
    ) {
        this.routeRepository = routeRepository;
        this.routeEventProducer = routeEventProducer;
    }

    public void findRouteByLatLon(final RideRequestedEventDTO event) {

        final double originLat = event.origin().latitude();
        final double originLon = event.origin().longitude();
        final double destLat = event.destination().latitude();
        final double destLon = event.destination().longitude();

        final Optional<NodeIdInfoProjection> originInfoOpt = routeRepository.findNearestNodeIds(originLat, originLon);
        final Optional<NodeIdInfoProjection> destInfoOpt = routeRepository.findNearestNodeIds(destLat, destLon);

        if (originInfoOpt.isEmpty() || destInfoOpt.isEmpty()) {
            throw new RuntimeException("Não foi possível localizar nós próximos a origem/destino no grafo");
        }

        final Long originDbId = originInfoOpt.get().getDbId();
        final Long destDbId = destInfoOpt.get().getDbId();

        final Optional<RouteResultProjection> resultOpt = routeRepository.findRouteWithAStar(
                GDS_GRAPH_NAME,
                originDbId,
                destDbId
        );

        if (resultOpt.isPresent()) {
            final RouteResultProjection result = resultOpt.get();

            final CalculatedRequestedRouteEvent routeEvent = CalculatedRequestedRouteEvent.from(
                    event.rideId(),
                    event.passengerId(),
                    result.getRoute(),
                    result.getTotalCost()
            );

            routeEventProducer.sendCalculatedRequestedRouteEvent(routeEvent);
        } else {
            log.warn("Nenhuma rota encontrada para a corrida {}.", event.rideId());
            // publicar um evento 'route.not-found' aqui)
        }
    }
}