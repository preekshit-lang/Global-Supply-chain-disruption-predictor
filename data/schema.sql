-- Supply Chain Disruption Predictor v2.0 - JDBC Database Schema
-- Compatible with MySQL and SQLite

CREATE DATABASE IF NOT EXISTS supply_chain_db;
USE supply_chain_db;

CREATE TABLE IF NOT EXISTS shipments (
    id VARCHAR(50) PRIMARY KEY,
    material_name VARCHAR(100) NOT NULL,
    supplier_id VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    route_id VARCHAR(50) NOT NULL,
    expected_days INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    delay_days INT NOT NULL,
    delay_reason VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS warehouse_stock (
    id VARCHAR(50) PRIMARY KEY,
    material_name VARCHAR(100) NOT NULL,
    warehouse_id VARCHAR(50) NOT NULL,
    available_units INT NOT NULL,
    reorder_threshold INT NOT NULL
);

CREATE TABLE IF NOT EXISTS delay_alerts (
    id VARCHAR(50) PRIMARY KEY,
    event_name VARCHAR(100) NOT NULL,
    shipment_id VARCHAR(50) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    message VARCHAR(255) NOT NULL
);
