CREATE POINT INDEX node_location_index IF NOT EXISTS
FOR (n:Node)
ON (n.location);

CREATE INDEX node_h3_index IF NOT EXISTS
FOR (n:Node)
ON (n.h3_index);