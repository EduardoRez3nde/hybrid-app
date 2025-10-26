package com.learning.logi.graph.api.infra;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.event.EventListener;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;

@Component
@DependsOn("neo4jMigrationsInitializer")
public class GraphProjectionCreator {

    private final Logger LOGGER = LoggerFactory.getLogger(GraphProjectionCreator.class);
    private final Neo4jClient neo4jClient;
    private static final String GDS_GRAPH_NAME = "road-graph";

    public GraphProjectionCreator(final Neo4jClient neo4jClient) {
        this.neo4jClient = neo4jClient;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createGraphs() {

        LOGGER.info("Initializing Graph Projections...");

        try {
            LOGGER.info("Dropping existing '{}' if exists...", GDS_GRAPH_NAME);
            neo4jClient.query("DROP GRAPH $graphName IF EXISTS")
                    .bind(GDS_GRAPH_NAME).to("graphName")
                    .run();
            LOGGER.info("Finished drop attempt for '{}'.", GDS_GRAPH_NAME);
        } catch (Exception e) {
            LOGGER.warn("Could not drop '{}': {}", GDS_GRAPH_NAME, e.getMessage());
        }

        try {
            LOGGER.info("Creating '{}' for general routing...", GDS_GRAPH_NAME);

            String roadGraphQuery = """
                        CALL gds.graph.project(
                            $graphName,
                            'Node',
                            {
                                ROAD: {
                                    properties: 'distance_m',
                                    orientation: 'NATURAL'
                                }
                            },
                            {
                                nodeProperties: ['lat', 'lon', 'h3_index']
                            }
                        ) YIELD graphName, nodeCount, relationshipCount;
                    """;

            neo4jClient.query(roadGraphQuery)
                    .bind(GDS_GRAPH_NAME).to("graphName")
                    .run();

            LOGGER.info("'{}' created successfully.", GDS_GRAPH_NAME);

        } catch (Exception e) {
            LOGGER.error("CRITICAL: Failed to create '{}'. Routing will not work.", GDS_GRAPH_NAME, e);
        }
    }
}