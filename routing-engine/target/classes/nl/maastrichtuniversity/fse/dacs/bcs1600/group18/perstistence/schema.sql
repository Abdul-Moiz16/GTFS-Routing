/* --------------------------------------------------------------------
   GTFS-routing engine schema
---------------------------------------------------------------------*/

/* ---------- CORE ORGANISATION TABLES ---------- */
CREATE TABLE IF NOT EXISTS agency (
    agency_id        VARCHAR(50)  PRIMARY KEY,
    agency_name      VARCHAR(255),
    agency_url       VARCHAR(255),
    agency_timezone  VARCHAR(50),
    agency_lang      VARCHAR(10),
    agency_phone     VARCHAR(50),
    agency_fare_url  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS calendar (
    service_id  VARCHAR(50) PRIMARY KEY,
    monday      INTEGER,
    tuesday     INTEGER,
    wednesday   INTEGER,
    thursday    INTEGER,
    friday      INTEGER,
    saturday    INTEGER,
    sunday      INTEGER,
    start_date  DATE,
    end_date    DATE
);

CREATE TABLE IF NOT EXISTS routes (
    route_id         VARCHAR(50)  PRIMARY KEY,
    agency_id        VARCHAR(50),
    route_short_name VARCHAR(50),
    route_long_name  VARCHAR(255),
    route_desc       TEXT,
    route_type       INTEGER,
    route_url        VARCHAR(255),
    FOREIGN KEY (agency_id) REFERENCES agency (agency_id)
);

/* ---------- GEOMETRY ---------- */
CREATE TABLE IF NOT EXISTS shapes (
    shape_id            VARCHAR(50),
    shape_pt_lat        REAL,
    shape_pt_lon        REAL,
    shape_pt_sequence   INTEGER,
    shape_dist_traveled REAL,
    PRIMARY KEY (shape_id, shape_pt_sequence)
);

/* ---------- STOPS & STOP-TIMES ---------- */
CREATE TABLE IF NOT EXISTS stops (
    stop_id             VARCHAR(50) PRIMARY KEY,
    stop_code           VARCHAR(50),
    stop_name           VARCHAR(255),
    stop_desc           TEXT,
    stop_lat            REAL,
    stop_lon            REAL,
    zone_id             VARCHAR(50),
    stop_url            VARCHAR(255),
    location_type       INTEGER,
    parent_station      VARCHAR(50),
    wheelchair_boarding INTEGER,
    platform_code       VARCHAR(50),
    veichle_type        INTEGER,
    radius              INTEGER,
    FOREIGN KEY (parent_station) REFERENCES stops (stop_id)
);

CREATE TABLE IF NOT EXISTS trips (
    trip_id               VARCHAR(50) PRIMARY KEY,
    route_id              VARCHAR(50),
    service_id            VARCHAR(50),
    trip_headsign         VARCHAR(255),
    direction_id          INTEGER,
    shape_id              VARCHAR(50),
    wheelchair_accessible INTEGER,
    bikes_allowed         INTEGER,
    max_delay             INTEGER,
    FOREIGN KEY (route_id)   REFERENCES routes   (route_id),
    FOREIGN KEY (service_id) REFERENCES calendar (service_id),
    FOREIGN KEY (shape_id)   REFERENCES shapes   (shape_id)
);

CREATE TABLE IF NOT EXISTS stop_times (
    trip_id              VARCHAR(50),
    arrival_time         TIME,
    departure_time       TIME,
    stop_id              VARCHAR(50),
    stop_sequence        INTEGER,
    stop_headsign        VARCHAR(255),
    pickup_type          INTEGER,
    drop_off_type        INTEGER,
    shape_dist_traveled  REAL,
    timepoint            INTEGER,
    PRIMARY KEY (trip_id, stop_sequence),
    FOREIGN KEY (trip_id) REFERENCES trips (trip_id),
    FOREIGN KEY (stop_id) REFERENCES stops (stop_id)
);

/* ---------- DATES & EXCEPTIONS ---------- */
CREATE TABLE IF NOT EXISTS calendar_dates (
    service_id     VARCHAR(50),
    date           DATE,
    exception_type INTEGER,
    PRIMARY KEY (service_id, date),
    FOREIGN KEY (service_id) REFERENCES calendar (service_id)
);

/* ---------- FARES ---------- */
CREATE TABLE IF NOT EXISTS fare_attributes (
    fare_id            VARCHAR(50) PRIMARY KEY,
    price              NUMERIC(10,2),
    currency_type      CHAR(3),
    payment_method     INTEGER,
    transfers          INTEGER,
    transfer_duration  INTEGER
);

CREATE TABLE IF NOT EXISTS fare_rules (
    fare_id        VARCHAR(50),
    route_id       VARCHAR(50),
    origin_id      VARCHAR(50),
    destination_id VARCHAR(50),
    contains_id    VARCHAR(50),
    FOREIGN KEY (fare_id)  REFERENCES fare_attributes (fare_id),
    FOREIGN KEY (route_id) REFERENCES routes          (route_id)
);

/* ---------- TRANSFERS & TRANSLATIONS ---------- */
CREATE TABLE IF NOT EXISTS transfers (
    from_stop_id      VARCHAR(50),
    to_stop_id        VARCHAR(50),
    transfer_type     INTEGER,
    min_transfer_time INTEGER,
    FOREIGN KEY (from_stop_id) REFERENCES stops (stop_id),
    FOREIGN KEY (to_stop_id)   REFERENCES stops (stop_id)
);

CREATE TABLE IF NOT EXISTS translations (
    table_name     VARCHAR(50),
    field_name     VARCHAR(50),
    language       CHAR(6),
    translation    TEXT,
    record_id      VARCHAR(50),
    record_sub_id  VARCHAR(50),
    PRIMARY KEY (table_name, field_name, language, record_id, record_sub_id)
);

/* ---------- FEED META ---------- */
CREATE TABLE IF NOT EXISTS feed_info (
    feed_publisher_name VARCHAR(255),
    feed_publisher_url  VARCHAR(255),
    feed_lang           CHAR(3),
    feed_start_date     DATE,
    feed_end_date       DATE,
    feed_version        VARCHAR(50)
);

/* ---------- EMISSIONS (custom) ---------- */
CREATE TABLE IF NOT EXISTS emissions (
    route_id                 VARCHAR(50),
    agency_id                VARCHAR(50),
    route_short_name         VARCHAR(100),
    type                     VARCHAR(50),
    avg_co2_per_vehicle_per_km REAL,
    avg_passenger_count      REAL,
    FOREIGN KEY (route_id)  REFERENCES routes  (route_id),
    FOREIGN KEY (agency_id) REFERENCES agency  (agency_id)
);

/* ---------- INDEXES FOR PERFORMANCE ---------- */
CREATE INDEX IF NOT EXISTS idx_stop_times_trip   ON stop_times (trip_id);
CREATE INDEX IF NOT EXISTS idx_stop_times_stop   ON stop_times (stop_id);
CREATE INDEX IF NOT EXISTS idx_transfers_from_to ON transfers  (from_stop_id, to_stop_id);
CREATE INDEX IF NOT EXISTS idx_shapes_id         ON shapes     (shape_id);
