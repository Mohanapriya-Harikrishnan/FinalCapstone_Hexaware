package com.evcharging.dao;

import com.evcharging.TestDatabase;
import com.evcharging.entity.*;
import com.evcharging.exception.*;
import com.evcharging.config.DBConnection;
import com.evcharging.service.IEVChargingService;
import com.evcharging.service.impl.EVChargingServiceImpl;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the service against a real MySQL test database (ev_charging_test).
 * The database is rebuilt from the project's SQL scripts before every test.
 *
 * Sample data used below (see database/02_sample_data.sql):
 *   chargers 1 and 4 = CCS2, charger 2 = Type 2, charger 3 = CHAdeMO but under MAINTENANCE, charger 7 = CHAdeMO
 *   vehicle 1 = CCS2 + Type 2, vehicle 4 = CHAdeMO + Type 2, vehicle 5 = Type 2 only, vehicle 8 = CCS2
 *   driver 1 has Rs 1500, driver 6 has Rs 50
 */
class EVChargingServiceTest {

    private static final LocalDateTime T10 = LocalDateTime.of(2030, 6, 1, 10, 0);
    private static final LocalDateTime T11 = T10.plusHours(1);
    private static final LocalDateTime T12 = T10.plusHours(2);

    private IEVChargingService service;

    @BeforeEach
    void freshDatabase() throws Exception {
        TestDatabase.reset();
        service = new EVChargingServiceImpl();
    }

    @AfterAll
    static void closeConnection() {
        DBConnection.close();
    }

    /** reserve -> confirm -> start, returns the session id */
    private int reserveAndStart(int vehicleId, int chargerId, LocalDateTime start) throws EVChargingException {
        int reservationId = service.reserveCharger(vehicleId, chargerId, start, start.plusHours(1));
        service.confirmReservation(reservationId);
        return service.startSession(reservationId);
    }

    // ---------------------------------------------------------------- BR1

    @Test
    void br1_freeSlotIsAccepted() throws Exception {
        int id = service.reserveCharger(1, 1, T10, T11);
        assertEquals(ReservationStatus.REQUESTED, service.getReservation(id).getStatus());
    }

    @Test
    void br1_overlappingSlotIsRejectedAndNothingIsSaved() throws Exception {
        service.reserveCharger(1, 1, T10, T11);
        int before = service.getReservationsByDriver(1).size() + service.getReservationsByDriver(1).size();

        // vehicle 8 also supports CCS2, so only the overlap can stop it
        assertThrows(ReservationOverlapException.class, () -> service.reserveCharger(8, 1, T10.plusMinutes(30), T12));
        assertEquals(before, service.getReservationsByDriver(1).size() * 2);
    }

    @Test
    void br1_backToBackSlotsAreAllowed() throws Exception {
        service.reserveCharger(1, 1, T10, T11);
        assertDoesNotThrow(() -> service.reserveCharger(8, 1, T11, T12));
    }

    @Test
    void br1_cancelledReservationFreesTheSlot() throws Exception {
        int first = service.reserveCharger(1, 1, T10, T11);
        service.cancelReservation(first);
        assertDoesNotThrow(() -> service.reserveCharger(8, 1, T10, T11));
    }

    // ---------------------------------------------------------------- BR2

    @Test
    void br2_compatibleVehicleIsAccepted() throws Exception {
        assertDoesNotThrow(() -> service.reserveCharger(1, 4, T10, T11)); // vehicle 1 supports CCS2, charger 4 is CCS2
    }

    @Test
    void br2_incompatibleVehicleIsRejected() {
        // vehicle 5 only supports Type 2, charger 1 is CCS2
        assertThrows(IncompatibleConnectorException.class, () -> service.reserveCharger(5, 1, T10, T11));
    }

    // ---------------------------------------------------------------- BR3

    @Test
    void br3_chargerInMaintenanceIsRejected() {
        assertThrows(ChargerUnderMaintenanceException.class, () -> service.reserveCharger(4, 3, T10, T11));
    }

    @Test
    void br3_chargerCanBeReservedOnceBackInService() throws Exception {
        Charger c = new Charger();
        c.setChargerId(3);
        c.setPowerKw(new BigDecimal("50"));
        c.setRatePerKwh(new BigDecimal("16.50"));
        c.setStatus(ChargerStatus.AVAILABLE);
        service.updateCharger(c);

        assertDoesNotThrow(() -> service.reserveCharger(4, 3, T10, T11));
    }

    // ---------------------------------------------------------------- BR4

    @Test
    void br4_invoiceIsPaidFromWalletWhenBalanceIsEnough() throws Exception {
        int sessionId = reserveAndStart(1, 1, T10);          // charger 1 costs Rs 18 per kWh

        Invoice invoice = service.endSession(sessionId, new BigDecimal("10"));

        assertEquals("180.00", invoice.getAmount().toPlainString());
        assertEquals("1320.00", service.getDriver(1).getWalletBalance().toPlainString());   // 1500 - 180
        assertEquals(13, service.getAllInvoices().size());
    }

    @Test
    void br4_invoiceLargerThanWalletIsRefusedAndRolledBack() throws Exception {
        int sessionId = reserveAndStart(6, 8, T10);          // driver 6 has Rs 50, charger 8 costs Rs 24 per kWh

        // 5 kWh x 24 = Rs 120, more than the wallet
        assertThrows(InsufficientBalanceException.class, () -> service.endSession(sessionId, new BigDecimal("5")));

        assertEquals("50.00", service.getDriver(6).getWalletBalance().toPlainString());
        assertEquals(SessionStatus.IN_PROGRESS, service.getSession(sessionId).getStatus());
        assertEquals(12, service.getAllInvoices().size());
    }

    @Test
    void br4_sessionCanBePaidAfterTopUp() throws Exception {
        int sessionId = reserveAndStart(6, 8, T10);
        assertThrows(InsufficientBalanceException.class, () -> service.endSession(sessionId, new BigDecimal("5")));

        service.addWalletBalance(6, new BigDecimal("100"));
        Invoice invoice = service.endSession(sessionId, new BigDecimal("5"));

        assertEquals("120.00", invoice.getAmount().toPlainString());
        assertEquals("30.00", service.getDriver(6).getWalletBalance().toPlainString());      // 50 + 100 - 120
    }

    // ---------------------------------------------------------------- lifecycle and calculation

    @Test
    void lifecycle_requestedToConfirmedToCompleted() throws Exception {
        int reservationId = service.reserveCharger(1, 1, T10, T11);
        assertEquals(ReservationStatus.REQUESTED, service.getReservation(reservationId).getStatus());

        service.confirmReservation(reservationId);
        assertEquals(ReservationStatus.CONFIRMED, service.getReservation(reservationId).getStatus());

        int sessionId = service.startSession(reservationId);
        service.endSession(sessionId, new BigDecimal("10"));
        assertEquals(ReservationStatus.COMPLETED, service.getReservation(reservationId).getStatus());
        assertEquals(SessionStatus.COMPLETED, service.getSession(sessionId).getStatus());
    }

    @Test
    void lifecycle_invoiceAmountForTwoSetsOfValues() throws Exception {
        // charger 1: Rs 18.00 per kWh
        int first = reserveAndStart(1, 1, T10);
        assertEquals("180.00", service.endSession(first, new BigDecimal("10")).getAmount().toPlainString());

        // charger 4: Rs 22.00 per kWh, 12.345 kWh -> 271.59
        int second = reserveAndStart(1, 4, T10);
        assertEquals("271.59", service.endSession(second, new BigDecimal("12.345")).getAmount().toPlainString());
    }

    @Test
    void lifecycle_cancelledReservationCannotBeConfirmedOrCancelledAgain() throws Exception {
        int id = service.reserveCharger(1, 1, T10, T11);
        service.cancelReservation(id);

        assertEquals(ReservationStatus.CANCELLED, service.getReservation(id).getStatus());
        assertThrows(InvalidStateException.class, () -> service.confirmReservation(id));
        assertThrows(InvalidStateException.class, () -> service.cancelReservation(id));
    }

    @Test
    void lifecycle_sessionNeedsConfirmedReservationAndCannotEndTwice() throws Exception {
        int id = service.reserveCharger(1, 1, T10, T11);
        assertThrows(InvalidStateException.class, () -> service.startSession(id));   // still REQUESTED

        service.confirmReservation(id);
        int sessionId = service.startSession(id);
        assertThrows(InvalidStateException.class, () -> service.cancelReservation(id)); // charging has started

        service.endSession(sessionId, new BigDecimal("5"));
        assertThrows(InvalidStateException.class, () -> service.endSession(sessionId, new BigDecimal("5")));
    }

    // ---------------------------------------------------------------- reports

    @Test
    void r1_stationUtilisationFromStoredProcedure() throws Exception {
        List<StationUtilisation> rows = service.getStationUtilisation(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7));

        assertEquals(5, rows.size());
        // ordered by utilisation, highest first
        assertEquals(List.of(2, 4, 1, 3, 5), rows.stream().map(StationUtilisation::stationId).toList());
        assertEquals(List.of("1.34", "0.89", "0.79", "0.60", "0.50"),
                rows.stream().map(r -> r.utilisationPct().toPlainString()).toList());
        assertEquals(270, rows.get(0).bookedMinutes());
    }

    @Test
    void r1_singleDayRangeChangesTheResult() throws Exception {
        // only reservation 1 (60 min, station 1) and reservation 2 (90 min, station 2) fall on 1 Dec
        List<StationUtilisation> rows = service.getStationUtilisation(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 1));
        assertEquals(2, rows.get(0).stationId());
        assertEquals("3.13", rows.get(0).utilisationPct().toPlainString());   // 90 / (2 chargers x 1440)
        assertEquals("1.39", rows.get(1).utilisationPct().toPlainString());   // 60 / (3 chargers x 1440)
    }

    @Test
    void r1_endDateBeforeStartDateIsRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.getStationUtilisation(LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 1)));
    }

    @Test
    void r2_revenuePerCity() throws Exception {
        List<CityRevenue> rows = service.getRevenueByCity();

        assertEquals(List.of("Chennai", "Bengaluru", "Hyderabad"), rows.stream().map(CityRevenue::city).toList());
        assertEquals(List.of("3290.00", "1723.00", "845.00"),
                rows.stream().map(r -> r.revenue().toPlainString()).toList());
        assertEquals(6, rows.get(0).invoiceCount());
    }

    @Test
    void r3_driversRankedByEnergy() throws Exception {
        List<DriverEnergy> rows = service.getDriverEnergyRanking();

        assertEquals(List.of(2, 1, 5, 3, 6, 4), rows.stream().map(DriverEnergy::driverId).toList());
        assertEquals(List.of("97.00", "60.00", "47.00", "41.40", "38.00", "27.70"),
                rows.stream().map(r -> r.totalEnergyKwh().toPlainString()).toList());
        assertEquals(1, rows.get(0).rank());
    }

    // ---------------------------------------------------------------- not found, validation, other FR

    @Test
    void unknownIdsRaiseRecordNotFound() {
        assertThrows(RecordNotFoundException.class, () -> service.getDriver(999));
        assertThrows(RecordNotFoundException.class, () -> service.getStation(999));
        assertThrows(RecordNotFoundException.class, () -> service.getReservation(999));
        assertThrows(RecordNotFoundException.class, () -> service.reserveCharger(999, 1, T10, T11));
        assertThrows(RecordNotFoundException.class, () -> service.reserveCharger(1, 999, T10, T11));
        assertThrows(RecordNotFoundException.class, () -> service.startSession(999));
        assertThrows(RecordNotFoundException.class, () -> service.endSession(999, BigDecimal.ONE));
        assertThrows(RecordNotFoundException.class, () -> service.addWalletBalance(999, BigDecimal.TEN));
    }

    @Test
    void invalidInputIsRejected() {
        Station noName = new Station();
        noName.setCity("Chennai");
        assertThrows(InvalidInputException.class, () -> service.addStation(noName));

        Driver badEmail = new Driver();
        badEmail.setFullName("Test Driver");
        badEmail.setEmail("not-an-email");
        assertThrows(InvalidInputException.class, () -> service.registerDriver(badEmail));

        Charger badPower = new Charger(0, 1, 1, new BigDecimal("-10"), new BigDecimal("15"), ChargerStatus.AVAILABLE);
        assertThrows(InvalidInputException.class, () -> service.addCharger(badPower));

        assertThrows(InvalidInputException.class, () -> service.reserveCharger(1, 1, T11, T10));              // end before start
        assertThrows(InvalidInputException.class, () -> service.reserveCharger(1, 1, LocalDateTime.of(2020, 1, 1, 9, 0), LocalDateTime.of(2020, 1, 1, 10, 0)));
        assertThrows(InvalidInputException.class, () -> service.addWalletBalance(1, BigDecimal.ZERO));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        Driver d = new Driver(0, "Another Arun", "arun.kumar@example.com", null, BigDecimal.ZERO);
        assertThrows(DuplicateRecordException.class, () -> service.registerDriver(d));
    }

    @Test
    void stationAndChargerCrud() throws Exception {
        Station s = new Station(0, "NANCOME Test Hub", "Coimbatore", "Avinashi Road");
        int stationId = service.addStation(s);
        assertEquals(1, service.searchStationsByCity("Coimbatore").size());

        s.setStationName("NANCOME Test Hub 2");
        service.updateStation(s);
        assertEquals("NANCOME Test Hub 2", service.getStation(stationId).getStationName());

        int chargerId = service.addCharger(new Charger(0, stationId, 1, new BigDecimal("30"), new BigDecimal("14"), ChargerStatus.AVAILABLE));
        assertEquals(1, service.getChargersByStation(stationId).size());

        // a station that still has chargers cannot be deleted
        assertThrows(EVChargingException.class, () -> service.removeStation(stationId));

        service.removeCharger(chargerId);
        service.removeStation(stationId);
        assertThrows(RecordNotFoundException.class, () -> service.getStation(stationId));
    }

    @Test
    void driverVehicleAndConnectorRegistration() throws Exception {
        int driverId = service.registerDriver(new Driver(0, "Test Driver", "test.driver@example.com", "9000000000", new BigDecimal("500")));
        int vehicleId = service.registerVehicle(new Vehicle(0, driverId, "tn01zz0001", "Tata Tiago EV"));

        service.addVehicleConnector(vehicleId, 1);
        assertThrows(DuplicateRecordException.class, () -> service.addVehicleConnector(vehicleId, 1));
        assertThrows(RecordNotFoundException.class, () -> service.addVehicleConnector(vehicleId, 99));

        assertEquals("TN01ZZ0001", service.getVehiclesByDriver(driverId).get(0).getRegistrationNo());
        // the new vehicle supports CCS2 only, so it can book charger 1 but not the Type 2 charger 2
        assertDoesNotThrow(() -> service.reserveCharger(vehicleId, 1, T10, T11));
        assertThrows(IncompatibleConnectorException.class, () -> service.reserveCharger(vehicleId, 2, T10, T11));
    }

    @Test
    void walletTopUpAddsToBalance() throws Exception {
        service.addWalletBalance(1, new BigDecimal("500"));
        assertEquals("2000.00", service.getDriver(1).getWalletBalance().toPlainString());
    }

    @Test
    void chargerSearchByCityAndConnector() throws Exception {
        // Chennai CCS2 chargers are 1 (Rs 18) and 4 (Rs 22), cheapest first
        List<ChargerSearchResult> ccs2 = service.searchChargers("Chennai", 1);
        assertEquals(List.of(1, 4), ccs2.stream().map(ChargerSearchResult::getChargerId).toList());

        // every connector type in Chennai, cheapest first
        List<ChargerSearchResult> all = service.searchChargers("chennai", null);
        assertEquals(List.of(2, 5, 3, 1, 4), all.stream().map(ChargerSearchResult::getChargerId).toList());

        assertTrue(service.searchChargers("Kochi", null).isEmpty());
    }

    @Test
    void invoicesOfADriverAreListed() throws Exception {
        assertEquals(3, service.getInvoicesByDriver(1).size());   // driver 1 has invoices 1, 6 and 10
        assertEquals(0, service.getInvoicesByDriver(6).stream().filter(i -> i.getAmount().signum() < 0).count());
    }
}
