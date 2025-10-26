package com.learning.logi.graph.api.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.neo4j.driver.types.Point;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Property;

@Getter
@Setter
@NoArgsConstructor
@Node("Node")
public class IntersectionNode {

    @Id
    private Long osmid;

    private Double lat;
    private Double lon;

    @Property("h3_index")
    private String h3Index;

    @Property("street_count")
    private Integer streetCount;

    private String highway;

    private Point location;
}
