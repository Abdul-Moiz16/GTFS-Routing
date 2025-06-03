SET foreign_key_checks = 0;   
SET GLOBAL local_infile=1;
DROP TABLE IF EXISTS agency;
CREATE TABLE agency (
                        agency_id       VARCHAR(64)  PRIMARY KEY,
                        agency_name     VARCHAR(255) NOT NULL,
                        agency_url      VARCHAR(255) NOT NULL,
                        agency_timezone VARCHAR(64)  NOT NULL,
                        agency_lang     VARCHAR(8),
                        agency_phone    VARCHAR(64),
                        agency_fare_url VARCHAR(255),
                        agency_email    VARCHAR(255)
);

DROP TABLE IF EXISTS stops;
CREATE TABLE stops (
                       stop_id              VARCHAR(64) PRIMARY KEY,
                       stop_code            VARCHAR(64),
                       stop_name            VARCHAR(255),
                       stop_desc            TEXT,
                       stop_lat             REAL,
                       stop_lon             REAL,
                       zone_id              VARCHAR(64),
                       stop_url             VARCHAR(255),
                       location_type        INTEGER,
                       parent_station       VARCHAR(64),
                       stop_timezone        VARCHAR(64),
                       wheelchair_boarding  INTEGER,
                       vehicle_type  INTEGER
);
CREATE INDEX idx_stops_lat_lon ON stops (stop_lat, stop_lon);

DROP TABLE IF EXISTS routes;
CREATE TABLE routes (
                        route_id         VARCHAR(64) PRIMARY KEY,
                        agency_id        VARCHAR(64),
                        route_short_name VARCHAR(64),
                        route_long_name  VARCHAR(255),
                        route_desc       TEXT,
                        route_type       INTEGER,
                        route_url        VARCHAR(255),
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
                       wheelchair_accessible INTEGER,
                       bikes_allowed         INTEGER,
                       max_delay         INTEGER,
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
    -- stop_headsign     VARCHAR(255),
    -- pickup_type       INTEGER,
    -- drop_off_type     INTEGER,
    -- shape_dist_traveled REAL,
    -- timepoint         INTEGER,
                            PRIMARY KEY (trip_id, stop_sequence,arrival_time,departure_time),
                            FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
                            FOREIGN KEY (stop_id) REFERENCES stops(stop_id)
);
CREATE INDEX idx_stoptimes_stop    ON stop_times (stop_id);
CREATE INDEX idx_stoptimes_depart  ON stop_times (stop_id, departure_time);
CREATE INDEX idx_stoptimes_tripseq ON stop_times (trip_id, stop_sequence);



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

DROP TABLE IF EXISTS emissions;
CREATE TABLE emissions (
                           route_id                    VARCHAR(64) PRIMARY KEY,
                           agency_id                    VARCHAR(64),
                           route_short_name                    VARCHAR(64),
                           type                    VARCHAR(64),
                           avg_co2_per_vehicle_per_km  REAL NOT NULL,
                           avg_passenger_count         REAL NOT NULL,
                           FOREIGN KEY (route_id) REFERENCES routes(route_id),
                           FOREIGN KEY (agency_id) REFERENCES agency(agency_id)
);
CREATE INDEX idx_emis_vals ON emissions (avg_co2_per_vehicle_per_km,
                                         avg_passenger_count);

CREATE OR REPLACE VIEW v_routes_with_agency AS
SELECT
    r.route_id,
    a.agency_name,
    r.route_short_name,
    r.route_long_name,
    r.route_type,
    a.agency_url,
    a.agency_timezone
FROM routes r
         LEFT JOIN agency a USING (agency_id);

CREATE OR REPLACE VIEW v_stop_routes AS
SELECT DISTINCT
    st.stop_id,
    r.route_id
FROM stop_times st
         JOIN trips  t USING (trip_id)
         JOIN routes r USING (route_id);

CREATE OR REPLACE VIEW v_connections AS
SELECT *
FROM (
         SELECT
             t.route_id,
             st.trip_id,
             st.stop_id                                                     AS from_stop_id,
             LEAD(st.stop_id)        OVER (PARTITION BY st.trip_id
                                       ORDER BY st.stop_sequence)      AS to_stop_id,
                 st.departure_time                                               AS dep_time,
             LEAD(st.arrival_time)   OVER (PARTITION BY st.trip_id
                                       ORDER BY st.stop_sequence)      AS arr_time,
                 LEAD(st.stop_sequence)  OVER (PARTITION BY st.trip_id
                                       ORDER BY st.stop_sequence)      AS to_stop_sequence
         FROM stop_times st
                  JOIN trips t USING (trip_id)
     ) AS c
WHERE c.to_stop_id IS NOT NULL;

CREATE OR REPLACE VIEW v_calendar_all_dates AS
WITH RECURSIVE dte (
     service_id, service_date, end_date,
     monday,tuesday,wednesday,thursday,friday,saturday,sunday
) AS (
     SELECT service_id, start_date, end_date,
            monday,tuesday,wednesday,thursday,friday,saturday,sunday
     FROM calendar
     UNION ALL
     SELECT service_id,
            DATE_ADD(service_date, INTERVAL 1 DAY),
            end_date,
            monday,tuesday,wednesday,thursday,friday,saturday,sunday
     FROM dte
     WHERE service_date < end_date
),
base_days AS (
     SELECT service_id, service_date
     FROM dte
     WHERE (
         (DAYOFWEEK(service_date) = 1 AND sunday    = 1) OR
         (DAYOFWEEK(service_date) = 2 AND monday    = 1) OR
         (DAYOFWEEK(service_date) = 3 AND tuesday   = 1) OR
         (DAYOFWEEK(service_date) = 4 AND wednesday = 1) OR
         (DAYOFWEEK(service_date) = 5 AND thursday  = 1) OR
         (DAYOFWEEK(service_date) = 6 AND friday    = 1) OR
         (DAYOFWEEK(service_date) = 7 AND saturday  = 1)
     )
),
added   AS (SELECT service_id, date AS service_date FROM calendar_dates WHERE exception_type = 1),
removed AS (SELECT service_id, date AS service_date FROM calendar_dates WHERE exception_type = 2)

SELECT *
FROM (
         SELECT * FROM base_days
         UNION
         SELECT * FROM added
     ) AS combined
WHERE (service_id, service_date) NOT IN (SELECT service_id, service_date FROM removed);

CREATE OR REPLACE VIEW v_emissions_by_route AS
SELECT
    r.route_id,
    r.route_short_name,
    r.route_long_name,
    e.avg_co2_per_vehicle_per_km,
    e.avg_passenger_count,
    ROUND(e.avg_co2_per_vehicle_per_km / NULLIF(e.avg_passenger_count,0), 1)
        AS g_co2_per_passenger_km
FROM routes r
         JOIN emissions e USING (route_id);

SET foreign_key_checks = 1;
