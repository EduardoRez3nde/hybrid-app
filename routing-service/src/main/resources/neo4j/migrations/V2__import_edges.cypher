CALL apoc.periodic.iterate(
"LOAD CSV WITH HEADERS FROM 'file:///edges_manaus.csv' AS row RETURN row",
"
WITH row,
     CASE
       WHEN row.osmid STARTS WITH '[' THEN toInteger(apoc.convert.fromJsonList(row.osmid)[0])
       ELSE toInteger(row.osmid)
     END AS osmid_single
MATCH (a:Node {osmid: toInteger(row.u)})
MATCH (b:Node {osmid: toInteger(row.v)})
CREATE (a)-[:ROAD {
    distance_m: toFloat(row.length),
    oneway: row.oneway,
    osmid: osmid_single
}]->(b)
FOREACH (_ IN CASE WHEN row.oneway='False' THEN [1] ELSE [] END |
    CREATE (b)-[:ROAD {
        distance_m: toFloat(row.length),
        oneway: row.oneway,
        osmid: osmid_single
    }]->(a)
)
", {batchSize: 1000, parallel: true}
);
