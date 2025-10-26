package com.learning.logi.graph.api.service;

import com.learning.logi.graph.api.events.CalculatedRequestedRouteEvent;
import com.learning.logi.graph.api.events.DomainEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;


@Slf4j
@Component
public class RouteEventProducer {

    @Value("${app.kafka.topics.calculated-requested-route-event}")
    private String calculatedRequestedRouteEvent;

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    public RouteEventProducer(
            final KafkaTemplate<String, DomainEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendCalculatedRequestedRouteEvent(final CalculatedRequestedRouteEvent event) {
        sendEvent(event, calculatedRequestedRouteEvent);
    }

    private void sendEvent(final DomainEvent event, final String topic) {

        final String key = event.getAggregateId();
        final CompletableFuture<SendResult<String, DomainEvent>> future = kafkaTemplate.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                final RecordMetadata metadata = result.getRecordMetadata();
                log.info("Evento {} enviado com sucesso para o tópico '{}', partição {}, offset {}. Chave: {}",
                        event.getClass().getName(), metadata.topic(), metadata.partition(), metadata.offset(), key);
            } else {
                log.error("Falha ao enviar {} para o Kafka com a chave {}. Erro: {}", event.getClass().getName(), key, ex.getMessage());
            }
        });
    }
}
