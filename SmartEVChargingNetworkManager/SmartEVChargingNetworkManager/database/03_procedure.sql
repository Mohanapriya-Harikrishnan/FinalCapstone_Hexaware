-- Stored procedure for report R1. Run after 01_schema.sql (02_sample_data.sql is not needed to create it).
-- Needs DELIMITER because the procedure body itself contains semicolons.
USE ev_charging_db;

DROP PROCEDURE IF EXISTS sp_station_utilisation;

DELIMITER $$

CREATE PROCEDURE sp_station_utilisation(IN p_from DATE, IN p_to DATE)
BEGIN
    -- minutes every charger of a station could have been used in the period
    -- booked minutes = length of the COMPLETED reservations that start in the period
    DECLARE v_days INT;
    SET v_days = DATEDIFF(p_to, p_from) + 1;

    SELECT s.station_id,
           s.station_name,
           s.city,
           COUNT(DISTINCT c.charger_id)                                         AS charger_count,
           COALESCE(SUM(TIMESTAMPDIFF(MINUTE, r.start_time, r.end_time)), 0)    AS booked_minutes,
           ROUND(COALESCE(SUM(TIMESTAMPDIFF(MINUTE, r.start_time, r.end_time)), 0) * 100
                 / (COUNT(DISTINCT c.charger_id) * v_days * 1440), 2)           AS utilisation_pct
    FROM station s
    JOIN charger c ON c.station_id = s.station_id
    LEFT JOIN reservation r
           ON r.charger_id = c.charger_id
          AND r.status = 'COMPLETED'
          AND r.start_time >= p_from
          AND r.start_time <  DATE_ADD(p_to, INTERVAL 1 DAY)
    GROUP BY s.station_id, s.station_name, s.city
    ORDER BY utilisation_pct DESC, s.station_id;
END$$

DELIMITER ;
