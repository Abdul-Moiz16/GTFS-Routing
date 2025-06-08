CREATE INDEX idx_stops_lat_lon ON stops (stop_lat, stop_lon);
CREATE INDEX idx_routes_agency ON routes (agency_id);
CREATE INDEX idx_routes_type ON routes (route_type);
CREATE INDEX idx_trips_route ON trips (route_id);
CREATE INDEX idx_trips_service ON trips (service_id);
CREATE INDEX idx_stoptimes_depart ON stop_times (stop_id, departure_time);
CREATE INDEX idx_stoptimes_tripseq ON stop_times (trip_id, stop_sequence);
CREATE INDEX idx_stop_times_departure ON stop_times(departure_time);
CREATE INDEX idx_stop_times_stop_id ON stop_times(stop_id);
CREATE INDEX idx_shapes_id ON shapes (shape_id);

ANALYZE TABLE stops, routes, trips, stop_times, shapes, transfers;