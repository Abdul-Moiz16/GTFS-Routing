-- Disable foreign key checks to allow dropping tables in any order
SET foreign_key_checks = 0;

-- Drop all views first
DROP VIEW IF EXISTS v_emissions_by_route;
DROP VIEW IF EXISTS v_calendar_all_dates;
DROP VIEW IF EXISTS v_connections;
DROP VIEW IF EXISTS v_stop_routes;
DROP VIEW IF EXISTS v_routes_with_agency;

-- Drop all tables
DROP TABLE IF EXISTS emissions;
DROP TABLE IF EXISTS transfers;
DROP TABLE IF EXISTS shapes;
DROP TABLE IF EXISTS stop_times;
DROP TABLE IF EXISTS trips;
DROP TABLE IF EXISTS calendar_dates;
DROP TABLE IF EXISTS calendar;
DROP TABLE IF EXISTS routes;
DROP TABLE IF EXISTS stops;
DROP TABLE IF EXISTS agency;

-- Re-enable foreign key checks
SET foreign_key_checks = 1;