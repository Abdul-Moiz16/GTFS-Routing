SET foreign_key_checks = 0;   
SET GLOBAL local_infile=1;
DROP TABLE IF EXISTS agency;
CREATE TABLE agency (
                        agency_id       VARCHAR(64)  PRIMARY KEY,
                        agency_name     VARCHAR(255) NOT NULL,
                        agency_url      VARCHAR(255) NOT NULL,
                        agency_timezone VARCHAR(64)  NOT NULL
);

DROP TABLE IF EXISTS stops;
CREATE TABLE stops (
                       stop_id              VARCHAR(64) PRIMARY KEY,
                       stop_name            VARCHAR(255),
                       stop_lat             REAL,
                       stop_lon             REAL,
                       vehicle_type         INTEGER
);
CREATE INDEX idx_stops_lat_lon ON stops (stop_lat, stop_lon);

DROP TABLE IF EXISTS routes;
CREATE TABLE routes (
                        route_id         VARCHAR(64) PRIMARY KEY,
                        agency_id        VARCHAR(64),
                        route_short_name VARCHAR(64),
                        route_long_name  VARCHAR(255),
                        route_type       INTEGER,
                        FOREIGN KEY (agency_id) REFERENCES agency(agency_id)
);
CREATE INDEX idx_routes_agency ON routes (agency_id);
CREATE INDEX idx_routes_type   ON routes (route_type);

DROP TABLE IF EXISTS calendar;
CREATE TABLE calendar (
                          service_id  VARCHAR(64) PRIMARY KEY,
                          monday      INTEGER, tuesday  INTEGER, wednesday INTEGER,
                          thursday    INTEGER, friday   INTEGER, saturday  INTEGER, sunday INTEGER,
                          start_date  DATE,
                          end_date    DATE
);

DROP TABLE IF EXISTS calendar_dates;
CREATE TABLE calendar_dates (
                                service_id     VARCHAR(64) NOT NULL,
                                date           DATE        NOT NULL,
                                exception_type INTEGER     NOT NULL,
                                PRIMARY KEY (service_id, date),
                                FOREIGN KEY (service_id) REFERENCES calendar(service_id)
);


DROP TABLE IF EXISTS trips;
CREATE TABLE trips (
                       route_id             VARCHAR(64) NOT NULL,
                       service_id           VARCHAR(64) NOT NULL,
                       trip_id              VARCHAR(64) PRIMARY KEY,
                       trip_headsign        VARCHAR(255),
                       direction_id         INTEGER,
                       shape_id             VARCHAR(64),
                       FOREIGN KEY (route_id)   REFERENCES routes(route_id),
                       FOREIGN KEY (service_id) REFERENCES calendar(service_id)
);
CREATE INDEX idx_trips_route   ON trips (route_id);
CREATE INDEX idx_trips_service ON trips (service_id);
CREATE INDEX idx_trips_shape   ON trips (shape_id);

DROP TABLE IF EXISTS stop_times;
CREATE TABLE stop_times (
    trip_id           VARCHAR(64) NOT NULL,
    arrival_time      TIME NOT NULL,
    departure_time    TIME NOT NULL,
    stop_id           VARCHAR(64) NOT NULL,
    stop_sequence     INTEGER     NOT NULL,
    PRIMARY KEY (trip_id, stop_sequence, arrival_time, departure_time)
    /* Foreign keys removed due to partitioning limitation */
)
PARTITION BY RANGE COLUMNS(departure_time) (
    PARTITION p0_early_morning VALUES LESS THAN ('06:00:00'),
    PARTITION p1_morning_peak VALUES LESS THAN ('09:00:00'),
    PARTITION p2_midday VALUES LESS THAN ('15:00:00'), 
    PARTITION p3_evening_peak VALUES LESS THAN ('19:00:00'),
    PARTITION p4_evening VALUES LESS THAN ('24:00:00'),
    PARTITION p5_next_day VALUES LESS THAN (MAXVALUE)
);

CREATE INDEX idx_stoptimes_depart  ON stop_times (stop_id, departure_time);
CREATE INDEX idx_stoptimes_tripseq ON stop_times (trip_id, stop_sequence);
CREATE INDEX idx_stop_times_departure ON stop_times(departure_time);
CREATE INDEX idx_stop_times_stop_id ON stop_times(stop_id);

DROP TABLE IF EXISTS shapes;
CREATE TABLE shapes (
                        shape_id            VARCHAR(64) NOT NULL,
                        shape_pt_lat        REAL        NOT NULL,
                        shape_pt_lon        REAL        NOT NULL,
                        shape_pt_sequence   INTEGER     NOT NULL,
                        shape_dist_traveled REAL,
                        PRIMARY KEY (shape_id, shape_pt_sequence)
);
CREATE INDEX idx_shapes_id ON shapes (shape_id);

DROP TABLE IF EXISTS transfers;
CREATE TABLE transfers (
                           from_stop_id       VARCHAR(64) NOT NULL,
                           to_stop_id         VARCHAR(64) NOT NULL,
                           transfer_type      INTEGER,
                           min_transfer_time  INTEGER,
                           PRIMARY KEY (from_stop_id, to_stop_id),
                           FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id),
                           FOREIGN KEY (to_stop_id)   REFERENCES stops(stop_id)
);
/* 1.1  Each row is a *leg* (consecutive pair of stops on one trip)  */
CREATE OR REPLACE VIEW v_leg AS
SELECT
    st1.stop_id        AS from_stop,
    st2.stop_id        AS to_stop,
    st1.departure_time AS dep,
    st2.arrival_time   AS arr,
    st1.trip_id,
    t.route_id,
    t.trip_headsign,
    r.route_short_name,
    r.route_long_name,
    r.route_type,
    COALESCE(a.agency_name,'') AS operator
FROM stop_times st1
JOIN stop_times st2
             ON st1.trip_id = st2.trip_id
            AND st2.stop_sequence = st1.stop_sequence + 1   -- **adjacent** stops
JOIN trips  t ON t.trip_id  = st1.trip_id
JOIN routes r ON r.route_id = t.route_id
LEFT JOIN agency a ON a.agency_id = r.agency_id
/* optional: calendar join to remove non-running service_ids */

;
SET foreign_key_checks = 1;
