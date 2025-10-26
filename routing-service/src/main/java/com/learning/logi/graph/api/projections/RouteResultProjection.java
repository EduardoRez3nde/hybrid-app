package com.learning.logi.graph.api.projections;

import com.learning.logi.graph.api.dto.LocationDTO;

import java.util.List;

public interface RouteResultProjection {

    List<LocationDTO> getRoute();
    double getTotalCost();
}

