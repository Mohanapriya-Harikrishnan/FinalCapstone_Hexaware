-- Smart EV Charging Network Manager : schema
-- Run this first. It drops and recreates the database, so don't run it on data you want to keep.

DROP DATABASE IF EXISTS ev_charging_db;
CREATE DATABASE ev_charging_db;
USE ev_charging_db;

-- ---------- master tables ----------

CREATE TABLE station (
    station_id   INT AUTO_INCREMENT PRIMARY KEY,
    station_name VARCHAR(100) NOT NULL,
    city         VARCHAR(60)  NOT NULL,
    address      VARCHAR(200),
    CONSTRAINT uq_station_name_city UNIQUE (station_name, city)
);

CREATE TABLE connector_type (
    connector_type_id INT AUTO_INCREMENT PRIMARY KEY,
    type_name         VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE driver (
    driver_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    phone          VARCHAR(15),
    wallet_balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_wallet_not_negative CHECK (wallet_balance >= 0)
);

-- ---------- tables that depend on the masters ----------

CREATE TABLE charger (
    charger_id        INT AUTO_INCREMENT PRIMARY KEY,
    station_id        INT NOT NULL,
    connector_type_id INT NOT NULL,
    power_kw          DECIMAL(6,2) NOT NULL,
    rate_per_kwh      DECIMAL(6,2) NOT NULL,
    status            ENUM('AVAILABLE','MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT fk_charger_station   FOREIGN KEY (station_id)        REFERENCES station(station_id),
    CONSTRAINT fk_charger_connector FOREIGN KEY (connector_type_id) REFERENCES connector_type(connector_type_id),
    CONSTRAINT chk_power_positive   CHECK (power_kw > 0),
    CONSTRAINT chk_rate_positive    CHECK (rate_per_kwh > 0)
);

CREATE TABLE vehicle (
    vehicle_id      INT AUTO_INCREMENT PRIMARY KEY,
    driver_id       INT NOT NULL,
    registration_no VARCHAR(20) NOT NULL UNIQUE,
    model           VARCHAR(60) NOT NULL,
    CONSTRAINT fk_vehicle_driver FOREIGN KEY (driver_id) REFERENCES driver(driver_id)
);

-- junction table: a vehicle can support many connector types and a connector type fits many vehicles
CREATE TABLE vehicle_connector (
    vehicle_id        INT NOT NULL,
    connector_type_id INT NOT NULL,
    PRIMARY KEY (vehicle_id, connector_type_id),
    CONSTRAINT fk_vc_vehicle   FOREIGN KEY (vehicle_id)        REFERENCES vehicle(vehicle_id),
    CONSTRAINT fk_vc_connector FOREIGN KEY (connector_type_id) REFERENCES connector_type(connector_type_id)
);

-- ---------- transaction tables ----------

CREATE TABLE reservation (
    reservation_id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id     INT NOT NULL,
    charger_id     INT NOT NULL,
    start_time     DATETIME NOT NULL,
    end_time       DATETIME NOT NULL,
    status         ENUM('REQUESTED','CONFIRMED','COMPLETED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
    CONSTRAINT fk_res_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle(vehicle_id),
    CONSTRAINT fk_res_charger FOREIGN KEY (charger_id) REFERENCES charger(charger_id),
    CONSTRAINT chk_slot_order CHECK (end_time > start_time),
    -- the overlap check (BR1) filters on charger + time, so this index helps it
    INDEX idx_res_charger_time (charger_id, start_time, end_time)
);

CREATE TABLE charging_session (
    session_id     INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT NOT NULL UNIQUE,   -- one reservation gives at most one session
    start_time     DATETIME NOT NULL,
    end_time       DATETIME,
    energy_kwh     DECIMAL(8,2),
    status         ENUM('IN_PROGRESS','COMPLETED') NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_session_reservation FOREIGN KEY (reservation_id) REFERENCES reservation(reservation_id),
    CONSTRAINT chk_energy_positive CHECK (energy_kwh IS NULL OR energy_kwh > 0)
);

CREATE TABLE invoice (
    invoice_id   INT AUTO_INCREMENT PRIMARY KEY,
    session_id   INT NOT NULL UNIQUE,     -- one session is billed once
    rate_per_kwh DECIMAL(6,2)  NOT NULL,  -- rate at the time of billing, so later tariff changes don't rewrite old bills
    amount       DECIMAL(10,2) NOT NULL,
    issued_at    DATETIME NOT NULL,
    CONSTRAINT fk_invoice_session FOREIGN KEY (session_id) REFERENCES charging_session(session_id),
    CONSTRAINT chk_amount_positive CHECK (amount > 0)
);

-- ---------- view used by reports R2 and R3 ----------
-- Joins an invoice back to the driver, the station and the city it was earned in.

CREATE VIEW v_invoice_details AS
SELECT i.invoice_id,
       i.issued_at,
       i.amount,
       cs.energy_kwh,
       d.driver_id,
       d.full_name AS driver_name,
       s.station_id,
       s.station_name,
       s.city
FROM invoice i
JOIN charging_session cs ON cs.session_id     = i.session_id
JOIN reservation r       ON r.reservation_id  = cs.reservation_id
JOIN vehicle v           ON v.vehicle_id      = r.vehicle_id
JOIN driver d            ON d.driver_id       = v.driver_id
JOIN charger c           ON c.charger_id      = r.charger_id
JOIN station s           ON s.station_id      = c.station_id;

select * from driver;
