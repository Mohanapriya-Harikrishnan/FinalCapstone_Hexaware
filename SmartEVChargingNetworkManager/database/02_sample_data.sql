-- Sample data. Run after 01_schema.sql.
USE ev_charging_db;

INSERT INTO station (station_name, city, address) VALUES
('NANCOME Anna Nagar',   'Chennai',   '2nd Avenue, Anna Nagar'),
('NANCOME OMR',          'Chennai',   'Thoraipakkam, Old Mahabalipuram Road'),
('NANCOME Indiranagar',  'Bengaluru', '100 Feet Road, Indiranagar'),
('NANCOME Whitefield',   'Bengaluru', 'ITPL Main Road, Whitefield'),
('NANCOME Gachibowli',   'Hyderabad', 'Financial District, Gachibowli');

INSERT INTO connector_type (type_name) VALUES
('CCS2'), ('Type 2'), ('CHAdeMO'), ('GB/T'), ('Bharat DC-001');

INSERT INTO driver (full_name, email, phone, wallet_balance) VALUES
('Arun Kumar',        'arun.kumar@example.com',   '9841000001', 1500.00),
('Meena Subramanian', 'meena.s@example.com',      '9841000002',  800.00),
('Karthik Raj',       'karthik.raj@example.com',  '9841000003', 2500.00),
('Divya Lakshmi',     'divya.l@example.com',      '9841000004',  300.00),
('Rahul Verma',       'rahul.verma@example.com',  '9841000005', 1200.00),
('Sneha Iyer',        'sneha.iyer@example.com',   '9841000006',   50.00);

-- charger_id: 1..12
INSERT INTO charger (station_id, connector_type_id, power_kw, rate_per_kwh, status) VALUES
(1, 1,  60.00, 18.00, 'AVAILABLE'),    -- 1
(1, 2,  22.00, 12.00, 'AVAILABLE'),    -- 2
(1, 3,  50.00, 16.50, 'MAINTENANCE'),  -- 3
(2, 1, 120.00, 22.00, 'AVAILABLE'),    -- 4
(2, 2,  22.00, 12.50, 'AVAILABLE'),    -- 5
(3, 1,  60.00, 19.00, 'AVAILABLE'),    -- 6
(3, 3,  50.00, 17.00, 'AVAILABLE'),    -- 7
(4, 1, 150.00, 24.00, 'AVAILABLE'),    -- 8
(4, 2,  11.00, 10.00, 'AVAILABLE'),    -- 9
(5, 1,  60.00, 17.50, 'AVAILABLE'),    -- 10
(5, 4,  60.00, 15.00, 'AVAILABLE'),    -- 11
(5, 5,  30.00, 11.00, 'AVAILABLE');    -- 12

INSERT INTO vehicle (driver_id, registration_no, model) VALUES
(1, 'TN09AB1234', 'Tata Nexon EV'),     -- 1
(2, 'TN10CD5678', 'MG ZS EV'),          -- 2
(3, 'KA01EF9012', 'Hyundai Kona'),      -- 3
(4, 'TN22GH3456', 'Nissan Leaf'),       -- 4
(5, 'KA05JK7890', 'Tata Tigor EV'),     -- 5
(6, 'TS07LM2345', 'Mahindra XUV400'),   -- 6
(5, 'TS09NP4321', 'BYD e6'),            -- 7
(1, 'TN07QR6789', 'Tata Punch EV');     -- 8

INSERT INTO vehicle_connector (vehicle_id, connector_type_id) VALUES
(1, 1), (1, 2),
(2, 1),
(3, 1), (3, 2),
(4, 3), (4, 2),
(5, 2),
(6, 1), (6, 2),
(7, 4), (7, 2),
(8, 1);

-- 12 completed, 2 cancelled, 2 confirmed, 2 requested
INSERT INTO reservation (vehicle_id, charger_id, start_time, end_time, status) VALUES
(1,  1, '2026-12-01 09:00:00', '2026-12-01 10:00:00', 'COMPLETED'),   -- 1
(2,  4, '2026-12-01 18:00:00', '2026-12-01 19:30:00', 'COMPLETED'),   -- 2
(3,  6, '2026-12-02 08:00:00', '2026-12-02 09:00:00', 'COMPLETED'),   -- 3
(4,  7, '2026-12-02 12:00:00', '2026-12-02 13:00:00', 'COMPLETED'),   -- 4
(5,  5, '2026-12-03 07:00:00', '2026-12-03 09:00:00', 'COMPLETED'),   -- 5
(1,  2, '2026-12-03 20:00:00', '2026-12-03 22:00:00', 'COMPLETED'),   -- 6
(6,  8, '2026-12-04 10:00:00', '2026-12-04 11:00:00', 'COMPLETED'),   -- 7
(7, 11, '2026-12-04 15:00:00', '2026-12-04 16:30:00', 'COMPLETED'),   -- 8
(3, 10, '2026-12-05 09:00:00', '2026-12-05 10:00:00', 'COMPLETED'),   -- 9
(8,  1, '2026-12-05 17:00:00', '2026-12-05 18:00:00', 'COMPLETED'),   -- 10
(2,  4, '2026-12-06 11:00:00', '2026-12-06 12:00:00', 'COMPLETED'),   -- 11
(4,  9, '2026-12-07 14:00:00', '2026-12-07 16:00:00', 'COMPLETED'),   -- 12
(6,  8, '2026-12-08 10:00:00', '2026-12-08 11:00:00', 'CANCELLED'),   -- 13
(5,  2, '2026-12-09 19:00:00', '2026-12-09 20:00:00', 'CANCELLED'),   -- 14
(1,  1, '2027-01-10 10:00:00', '2027-01-10 11:00:00', 'CONFIRMED'),   -- 15
(3,  6, '2027-01-10 14:00:00', '2027-01-10 15:00:00', 'CONFIRMED'),   -- 16
(2,  4, '2027-01-11 09:00:00', '2027-01-11 10:00:00', 'REQUESTED'),   -- 17
(7, 11, '2027-01-12 16:00:00', '2027-01-12 17:00:00', 'REQUESTED');   -- 18

-- sessions for the 12 completed reservations (session_id matches reservation_id)
INSERT INTO charging_session (reservation_id, start_time, end_time, energy_kwh, status) VALUES
( 1, '2026-12-01 09:02:00', '2026-12-01 09:55:00', 24.50, 'COMPLETED'),
( 2, '2026-12-01 18:00:00', '2026-12-01 19:25:00', 55.00, 'COMPLETED'),
( 3, '2026-12-02 08:05:00', '2026-12-02 08:58:00', 21.40, 'COMPLETED'),
( 4, '2026-12-02 12:00:00', '2026-12-02 12:52:00', 18.20, 'COMPLETED'),
( 5, '2026-12-03 07:00:00', '2026-12-03 08:50:00', 14.00, 'COMPLETED'),
( 6, '2026-12-03 20:00:00', '2026-12-03 21:55:00', 16.50, 'COMPLETED'),
( 7, '2026-12-04 10:00:00', '2026-12-04 10:50:00', 38.00, 'COMPLETED'),
( 8, '2026-12-04 15:00:00', '2026-12-04 16:20:00', 33.00, 'COMPLETED'),
( 9, '2026-12-05 09:00:00', '2026-12-05 09:48:00', 20.00, 'COMPLETED'),
(10, '2026-12-05 17:00:00', '2026-12-05 17:45:00', 19.00, 'COMPLETED'),
(11, '2026-12-06 11:00:00', '2026-12-06 11:55:00', 42.00, 'COMPLETED'),
(12, '2026-12-07 14:00:00', '2026-12-07 15:50:00',  9.50, 'COMPLETED');

-- amount = energy_kwh * rate_per_kwh of that charger
INSERT INTO invoice (session_id, rate_per_kwh, amount, issued_at) VALUES
( 1, 18.00,  441.00, '2026-12-01 09:55:00'),
( 2, 22.00, 1210.00, '2026-12-01 19:25:00'),
( 3, 19.00,  406.60, '2026-12-02 08:58:00'),
( 4, 17.00,  309.40, '2026-12-02 12:52:00'),
( 5, 12.50,  175.00, '2026-12-03 08:50:00'),
( 6, 12.00,  198.00, '2026-12-03 21:55:00'),
( 7, 24.00,  912.00, '2026-12-04 10:50:00'),
( 8, 15.00,  495.00, '2026-12-04 16:20:00'),
( 9, 17.50,  350.00, '2026-12-05 09:48:00'),
(10, 18.00,  342.00, '2026-12-05 17:45:00'),
(11, 22.00,  924.00, '2026-12-06 11:55:00'),
(12, 10.00,   95.00, '2026-12-07 15:50:00');


