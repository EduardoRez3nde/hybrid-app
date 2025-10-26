package com.learning.logi.graph.api.consumers;

import com.learning.logi.graph.api.dto.RideRequestedEventDTO;
import com.learning.logi.graph.api.service.RouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RideConsumer {

    private final RouteService routeService;

    public RideConsumer(final RouteService routeService) {
        this.routeService = routeService;
    }

    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 1000, multiplier = 2.0),
            dltTopicSuffix = ".DLT")
    @KafkaListener(
            topics = "${app.kafka.topics.ride-request-event}",
            groupId = "${spring.kafka.consumer.group-id}")
    public void handleRideRequestedEvent(@Payload final RideRequestedEventDTO event, final Acknowledgment ack) {

        log.info("Pedido de corrida recebido {} para cálculo de rota.", event.rideId());

        try {
            routeService.findRouteByLatLon(event);

            ack.acknowledge();
            log.info("Evento de solicitação de corrida para o rideId: {} processado com sucesso.", event.rideId());

        } catch (Exception e) {
            log.error("Falha no processo de cálculo de rota para a corrida {}. ", event.rideId(), e);
            throw new RuntimeException("Route Failed.", e);
        }
    }
}
