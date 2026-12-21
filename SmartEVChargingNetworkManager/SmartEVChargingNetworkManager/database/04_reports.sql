-- Report queries. Run after the schema, sample data and 03_procedure.sql.
USE ev_charging_db;

-- R1: utilisation percentage per station (stored procedure, any date range)
CALL sp_station_utilisation('2026-12-01', '2026-12-07');

-- R2: revenue per city (uses the v_invoice_details view)
SELECT city,
       COUNT(*)    AS invoices,
       SUM(amount) AS revenue
FROM v_invoice_details
GROUP BY city
ORDER BY revenue DESC;

-- R3: drivers ranked by energy consumed
SELECT RANK() OVER (ORDER BY SUM(energy_kwh) DESC) AS rank_no,
       driver_id,
       driver_name,
       COUNT(*)        AS sessions,
       SUM(energy_kwh) AS total_energy_kwh
FROM v_invoice_details
GROUP BY driver_id, driver_name
ORDER BY total_energy_kwh DESC;
