/* =======================================================================
   GTFS FULL SCHEMA  –  MySQL 8 / MariaDB 10.4 / SQLite 3.33  (May 2025)
   -----------------------------------------------------------------------
   • All core, conditionally-required, optional & custom (emissions) files
   • Foreign-key checks are disabled only while we rebuild everything
   • Views at the bottom help during development & analytics
   =======================================================================*/

--SET foreign_key_checks = 0;   -- avoid “cannot drop … referenced” errors

/* ---------- 1. CORE GTFS TABLES -------------------------------------- */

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
    FOREIGN KEY (parent_station) REFERENCES stops(stop_id)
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
    route_color      CHAR(6),
    route_text_color CHAR(6),
    route_sort_order INTEGER,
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
    exception_type INTEGER     NOT NULL,  -- 1 = added, 2 = removed
    PRIMARY KEY (service_id, date),
    FOREIGN KEY (service_id) REFERENCES calendar(service_id)
);

DROP TABLE IF EXISTS trips;
CREATE TABLE trips (
    trip_id              VARCHAR(64) PRIMARY KEY,
    route_id             VARCHAR(64) NOT NULL,
    service_id           VARCHAR(64) NOT NULL,
    trip_headsign        VARCHAR(255),
    trip_short_name      VARCHAR(64),
    direction_id         INTEGER,
    block_id             VARCHAR(64),
    shape_id             VARCHAR(64),
    wheelchair_accessible INTEGER,
    bikes_allowed         INTEGER,
    FOREIGN KEY (route_id)   REFERENCES routes(route_id),
    FOREIGN KEY (service_id) REFERENCES calendar(service_id)
);
CREATE INDEX idx_trips_route   ON trips (route_id);
CREATE INDEX idx_trips_service ON trips (service_id);
CREATE INDEX idx_trips_shape   ON trips (shape_id);

DROP TABLE IF EXISTS stop_times;
CREATE TABLE stop_times (
    trip_id           VARCHAR(64) NOT NULL,
    arrival_time      VARCHAR(8),
    departure_time    VARCHAR(8),
    stop_id           VARCHAR(64) NOT NULL,
    stop_sequence     INTEGER     NOT NULL,
    stop_headsign     VARCHAR(255),
    pickup_type       INTEGER,
    drop_off_type     INTEGER,
    shape_dist_traveled REAL,
    timepoint         INTEGER,
    PRIMARY KEY (trip_id, stop_sequence),
    FOREIGN KEY (trip_id) REFERENCES trips(trip_id),
    FOREIGN KEY (stop_id) REFERENCES stops(stop_id)
);
CREATE INDEX idx_stoptimes_stop    ON stop_times (stop_id);
CREATE INDEX idx_stoptimes_depart  ON stop_times (stop_id, departure_time);
CREATE INDEX idx_stoptimes_tripseq ON stop_times (trip_id, stop_sequence);

/* ---------- 2. FREQUENCY-BASED SERVICE (conditionally required) ------ */

DROP TABLE IF EXISTS frequencies;
CREATE TABLE frequencies (
    trip_id      VARCHAR(64) NOT NULL,
    start_time   VARCHAR(8)  NOT NULL,
    end_time     VARCHAR(8)  NOT NULL,
    headway_secs INTEGER     NOT NULL,
    exact_times  INTEGER,
    prior_period INTEGER,
    PRIMARY KEY (trip_id, start_time),
    FOREIGN KEY (trip_id) REFERENCES trips(trip_id)
);
CREATE INDEX idx_freq_trip ON frequencies (trip_id);

/* ---------- 3. FARES (v1 + v2) -------------------------------------- */

-- v1
DROP TABLE IF EXISTS fare_attributes;
CREATE TABLE fare_attributes (
    fare_id           VARCHAR(64) PRIMARY KEY,
    price             REAL,
    currency_type     CHAR(3),
    payment_method    INTEGER,
    transfers         INTEGER,
    agency_id         VARCHAR(64),
    transfer_duration INTEGER,
    FOREIGN KEY (agency_id) REFERENCES agency(agency_id)
);
CREATE INDEX idx_fare_attr_agency ON fare_attributes (agency_id);

DROP TABLE IF EXISTS fare_rules;
CREATE TABLE fare_rules (
    fare_id        VARCHAR(64) NOT NULL,
    route_id       VARCHAR(64),
    origin_id      VARCHAR(64),
    destination_id VARCHAR(64),
    contains_id    VARCHAR(64),
    PRIMARY KEY (fare_id, route_id, origin_id, destination_id, contains_id),
    FOREIGN KEY (fare_id)  REFERENCES fare_attributes(fare_id),
    FOREIGN KEY (route_id) REFERENCES routes(route_id)
);
CREATE INDEX idx_farerules_route ON fare_rules (route_id);

-- v2 (media, rider categories, products, rules)
DROP TABLE IF EXISTS fare_media;
CREATE TABLE fare_media (
    fare_media_id   VARCHAR(64) PRIMARY KEY,
    fare_media_name VARCHAR(255),
    fare_media_type INTEGER          -- 0=unknown, 1=paper, 2=card …
);

DROP TABLE IF EXISTS rider_categories;
CREATE TABLE rider_categories (
    rider_category_id   VARCHAR(64) PRIMARY KEY,
    rider_category_name VARCHAR(255),
    rider_category_desc TEXT,
    eligibility_url     VARCHAR(255)
);

DROP TABLE IF EXISTS fare_products;
CREATE TABLE fare_products (
    fare_product_id   VARCHAR(64) PRIMARY KEY,
    fare_product_name VARCHAR(255),
    fare_media_id     VARCHAR(64),
    amount            REAL,
    currency          CHAR(3),
    rider_category_id VARCHAR(64),
    FOREIGN KEY (fare_media_id)     REFERENCES fare_media(fare_media_id),
    FOREIGN KEY (rider_category_id) REFERENCES rider_categories(rider_category_id)
);
CREATE INDEX idx_fareprod_media ON fare_products (fare_media_id);
CREATE INDEX idx_fareprod_rider ON fare_products (rider_category_id);

DROP TABLE IF EXISTS fare_leg_rules;
CREATE TABLE fare_leg_rules (
    id                  INTEGER PRIMARY KEY,
    fare_product_id     VARCHAR(64) NOT NULL,
    leg_group_id        VARCHAR(64),
    from_stop_id        VARCHAR(64),
    to_stop_id          VARCHAR(64),
    from_area_id        VARCHAR(64),
    to_area_id          VARCHAR(64),
    from_zone_id        VARCHAR(64),
    to_zone_id          VARCHAR(64),
    route_id            VARCHAR(64),
    route_type          INTEGER,
    timeframe_group_id  VARCHAR(64),
    rule_priority       INTEGER,
    FOREIGN KEY (fare_product_id) REFERENCES fare_products(fare_product_id),
    FOREIGN KEY (route_id)        REFERENCES routes(route_id)
);
CREATE INDEX idx_legrule_product ON fare_leg_rules (fare_product_id);
CREATE INDEX idx_legrule_route   ON fare_leg_rules (route_id);

DROP TABLE IF EXISTS fare_leg_join_rules;
CREATE TABLE fare_leg_join_rules (
    from_leg_group_id VARCHAR(64) NOT NULL,
    to_leg_group_id   VARCHAR(64) NOT NULL,
    from_stop_id      VARCHAR(64),
    to_stop_id        VARCHAR(64),
    PRIMARY KEY (from_leg_group_id, to_leg_group_id, from_stop_id, to_stop_id)
);

DROP TABLE IF EXISTS fare_transfer_rules;
CREATE TABLE fare_transfer_rules (
    from_leg_group_id     VARCHAR(64) NOT NULL,
    to_leg_group_id       VARCHAR(64) NOT NULL,
    transfer_count        INTEGER,
    duration_limit        INTEGER,
    duration_limit_type   INTEGER,
    allowed_transfer_flag INTEGER,
    PRIMARY KEY (from_leg_group_id, to_leg_group_id, transfer_count)
);

DROP TABLE IF EXISTS timeframes;
CREATE TABLE timeframes (
    timeframe_group_id VARCHAR(64) NOT NULL,
    service_id         VARCHAR(64) NOT NULL,
    start_time         VARCHAR(8),
    end_time           VARCHAR(8),
    PRIMARY KEY (timeframe_group_id, service_id, start_time),
    FOREIGN KEY (service_id) REFERENCES calendar(service_id)
);
CREATE INDEX idx_timeframes_group ON timeframes (timeframe_group_id);

/* ---------- 4. SUPPORT / OPTIONAL FILES ----------------------------- */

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

DROP TABLE IF EXISTS pathways;
CREATE TABLE pathways (
    pathway_id             VARCHAR(64) PRIMARY KEY,
    from_stop_id           VARCHAR(64) NOT NULL,
    to_stop_id             VARCHAR(64) NOT NULL,
    pathway_mode           INTEGER,
    is_bidirectional       INTEGER,
    length                 REAL,
    traversal_time         INTEGER,
    stair_count            INTEGER,
    max_slope              REAL,
    min_width              REAL,
    signposted_as          VARCHAR(255),
    reversed_signposted_as VARCHAR(255),
    FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id),
    FOREIGN KEY (to_stop_id)   REFERENCES stops(stop_id)
);
CREATE INDEX idx_path_from_to ON pathways (from_stop_id, to_stop_id);

DROP TABLE IF EXISTS levels;
CREATE TABLE levels (
    level_id    VARCHAR(64) PRIMARY KEY,
    level_index REAL NOT NULL,
    level_name  VARCHAR(255)
);

DROP TABLE IF EXISTS feed_info;
CREATE TABLE feed_info (
    feed_publisher_name  VARCHAR(255) NOT NULL,
    feed_publisher_url   VARCHAR(255) NOT NULL,
    feed_lang            VARCHAR(8)   NOT NULL,
    default_lang         VARCHAR(8),
    feed_start_date      DATE,
    feed_end_date        DATE,
    feed_version         VARCHAR(64),
    feed_contact_email   VARCHAR(255),
    feed_contact_url     VARCHAR(255)
);

/* --- translations: fixed version (no COALESCE in PK, MySQL-safe) ---- */
DROP TABLE IF EXISTS translations;
CREATE TABLE translations (
    table_name     VARCHAR(32)  NOT NULL,
    field_name     VARCHAR(64)  NOT NULL,
    language       CHAR(2)      NOT NULL,
    translation    TEXT         NOT NULL,
    record_id      VARCHAR(64)  NOT NULL DEFAULT '',
    record_sub_id  VARCHAR(64)  NOT NULL DEFAULT '',
    field_value    VARCHAR(255) NOT NULL DEFAULT '',
    PRIMARY KEY (
        table_name, field_name, language,
        record_id, record_sub_id, field_value
    )
);
CREATE INDEX idx_trans_lang ON translations (language);

/* --- attributions ---------------------------------------------------- */
DROP TABLE IF EXISTS attributions;
CREATE TABLE attributions (
    attribution_id    VARCHAR(64) PRIMARY KEY,
    agency_id         VARCHAR(64),
    route_id          VARCHAR(64),
    trip_id           VARCHAR(64),
    organization_name VARCHAR(255) NOT NULL,
    is_producer       INTEGER,
    is_operator       INTEGER,
    is_authority      INTEGER,
    attribution_url   VARCHAR(255),
    attribution_email VARCHAR(255),
    attribution_phone VARCHAR(64),
    FOREIGN KEY (agency_id) REFERENCES agency(agency_id),
    FOREIGN KEY (route_id)  REFERENCES routes(route_id),
    FOREIGN KEY (trip_id)   REFERENCES trips(trip_id)
);
CREATE INDEX idx_attr_agency ON attributions (agency_id);
CREATE INDEX idx_attr_route  ON attributions (route_id);
CREATE INDEX idx_attr_trip   ON attributions (trip_id);

/* ---------- 5. CUSTOM EXTENSION: emissions.txt ----------------------- */

DROP TABLE IF EXISTS emissions;
CREATE TABLE emissions (
    route_id                    VARCHAR(64) PRIMARY KEY,
    avg_co2_per_vehicle_per_km  REAL NOT NULL,   -- grams per vehicle-km
    avg_passenger_count         REAL NOT NULL,   -- persons per vehicle
    FOREIGN KEY (route_id) REFERENCES routes(route_id)
);
CREATE INDEX idx_emis_vals ON emissions (avg_co2_per_vehicle_per_km,
                                         avg_passenger_count);

/* =====================================================================
   VIEWS (helpful for dev / analytics)                                  */

/* ---------- V1. routes + agency metadata ------------------ */
DROP VIEW IF EXISTS v_routes_with_agency;
CREATE VIEW v_routes_with_agency AS
SELECT
    r.route_id,
    a.agency_name,
    r.route_short_name,
    r.route_long_name,
    r.route_type,
    r.route_color,
    r.route_text_color,
    a.agency_url,
    a.agency_timezone
FROM routes r
LEFT JOIN agency a USING (agency_id);

/* ---------- V2. stops served by each route ---------------- */
DROP VIEW IF EXISTS v_stop_routes;
CREATE VIEW v_stop_routes AS
SELECT DISTINCT
       st.stop_id,
       r.route_id
FROM stop_times st
JOIN trips  t USING (trip_id)
JOIN routes r USING (route_id);

/* ---------- V3. connection-scan edge list ----------------- */
DROP VIEW IF EXISTS v_connections;
CREATE VIEW v_connections AS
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

/* ---------- V4. calendar expanded to service dates -------- */
DROP VIEW IF EXISTS v_calendar_all_dates;
CREATE VIEW v_calendar_all_dates AS
WITH RECURSIVE dte(
     service_id, service_date, end_date,
     monday,tuesday,wednesday,thursday,friday,saturday,sunday
) AS (
     SELECT service_id, start_date, end_date,
            monday,tuesday,wednesday,thursday,friday,saturday,sunday
     FROM calendar
     UNION ALL
     SELECT service_id,
            date(service_date,'+1 day'),
            end_date,
            monday,tuesday,wednesday,thursday,friday,saturday,sunday
     FROM dte
     WHERE service_date < end_date
),
base_days AS (
     SELECT service_id, service_date
     FROM dte
     WHERE (
         (strftime('%w',service_date)='0' AND sunday    =1) OR
         (strftime('%w',service_date)='1' AND monday    =1) OR
         (strftime('%w',service_date)='2' AND tuesday   =1) OR
         (strftime('%w',service_date)='3' AND wednesday =1) OR
         (strftime('%w',service_date)='4' AND thursday  =1) OR
         (strftime('%w',service_date)='5' AND friday    =1) OR
         (strftime('%w',service_date)='6' AND saturday  =1)
     )
),
added   AS (SELECT service_id, date AS service_date FROM calendar_dates WHERE exception_type = 1),
removed AS (SELECT service_id, date AS service_date FROM calendar_dates WHERE exception_type = 2)
SELECT * FROM base_days
UNION ALL SELECT * FROM added
EXCEPT     SELECT * FROM removed;

/* ---------- V5. per-route CO₂ figures --------------------- */
DROP VIEW IF EXISTS v_emissions_by_route;
CREATE VIEW v_emissions_by_route AS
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


/* =====================================================================
   OPTIONAL – uncomment if you actually want spatial indexes in MySQL.
   MySQL allows ONE geometry column per SPATIAL index, so we generate a
   POINT column first. Comment out or delete if you don’t need it.       */


-- ALTER TABLE stops
--   ADD COLUMN geom POINT NOT NULL
--     SRID 4326
--     GENERATED ALWAYS AS (ST_SRID(POINT(stop_lon, stop_lat), 4326)) STORED,
--   ADD SPATIAL INDEX spx_stops (geom);

-- ALTER TABLE shapes
--   ADD COLUMN geom POINT NOT NULL
--     SRID 4326
--     GENERATED ALWAYS AS (ST_SRID(POINT(shape_pt_lon, shape_pt_lat), 4326)) STORED,
--   ADD SPATIAL INDEX spx_shapes (geom);


/* ===================================================================== */
--SET foreign_key_checks = 1;   -- back to normal safety mode
