package com.learning.logi.graph.api.repository;

import com.learning.logi.graph.api.entity.IntersectionNode;
import com.learning.logi.graph.api.projections.NodeIdInfoProjection;
import com.learning.logi.graph.api.projections.RouteResultProjection;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RouteRepository extends Neo4jRepository<IntersectionNode, Long> {

    @Query("""
        MATCH (n:Node)
        WITH n, point({latitude: $lat, longitude: $lon}) AS p
        ORDER BY distance(n.location, p) ASC
        LIMIT 1
        RETURN n.osmid AS osmid, id(n) AS dbId
    """)
    Optional<NodeIdInfoProjection> findNearestNodeIds(final double lat, final double lon);


    @Query("""
        CALL gds.shortestPath.astar.stream($graphName, {
            sourceNode: $originDbId,
            targetNode: $destDbId,
            relationshipWeightProperty: 'distance_m',
            latitudeProperty: 'lat',
            longitudeProperty: 'lon'
        })
        YIELD nodeIds, totalCost
        RETURN [id IN nodeIds | {
                    lat: gds.util.asNode(id).lat, 
                    lon: gds.util.asNode(id).lon
                }] AS routePoints, 
               totalCost
        
        LIMIT 1
    """)
    Optional<RouteResultProjection> findRouteWithAStar(
            @Param("graphName") final String graphName,
            @Param("originDbId") final Long originDbId,
            @Param("destDbId") final Long destDbId
    );
}