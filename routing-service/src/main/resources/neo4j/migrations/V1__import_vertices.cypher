CALL apoc.periodic.iterate(
"LOAD CSV WITH HEADERS FROM 'file:///nodes_manaus.csv' AS row RETURN row",
"
MERGE (n:Node {osmid: toInteger(row.osmid)})
SET n.lat = toFloat(row.y),
    n.lon = toFloat(row.x),
    n.street_count = toInteger(row.street_count),
    n.highway = row.highway,
    n.geometry = row.geometry,
    n.h3_index = row.h3_index,
    n.location = point({latitude: toFloat(row.y), longitude: toFloat(row.x)})
", {batchSize: 1000, parallel: true}
);