package com.learning.logi.graph.api.configuration.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.ride-route-calculated-event}")
    private String rideRouteCalculatedTopic;

    @Bean
    public KafkaAdmin.NewTopics topics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder
                        .name(rideRouteCalculatedTopic)
                        .partitions(3)
                        .replicas(1)
                        .compact()
                        .build()
        );
    }
}

