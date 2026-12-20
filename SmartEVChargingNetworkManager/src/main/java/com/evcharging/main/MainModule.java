package com.evcharging.main;

import com.evcharging.ai.AIConfig;
import com.evcharging.ai.AIServiceException;
import com.evcharging.ai.AIServiceImpl;
import com.evcharging.ai.EVChatbot;
import com.evcharging.entity.*;
import com.evcharging.exception.EVChargingException;
import com.evcharging.service.IEVChargingService;
import com.evcharging.service.impl.EVChargingServiceImpl;
import com.evcharging.util.DBConnection;
import com.evcharging.util.InvoiceCsvWriter;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Menu-driven console application for the Smart EV Charging Network Manager.
 * It only talks to IEVChargingService; SQL lives in the DAO layer and business rules in services.
 */
public class MainModule {

    private final IEVChargingService service;
    private final ConsoleInput in;

    public MainModule(IEVChargingService service, ConsoleInput in) {
        this.service = service;
        this.in = in;
    }

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("   Smart EV Charging Network Manager");
        System.out.println("==============================================");

        IEVChargingService service;
        try {
            service = new EVChargingServiceImpl();
        } catch (EVChargingException e) {
            System.out.println("Cannot start: " + e.getMessage());
            System.out.println("Check db.properties and make sure MySQL is running.");
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new MainModule(service, new ConsoleInput(scanner)).run();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting.");
        } finally {
            DBConnection.close();
        }
        System.out.println("Goodbye!");
    }

    // ------------------------------------------------------------------
    // Menus
    // ------------------------------------------------------------------

    private void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Driver menu");
            System.out.println("2. Station operator menu");
            System.out.println("3. EV Smart Assistant");
            System.out.println("0. Exit");
            switch (in.readInt("Choose: ")) {
                case 1 -> driverMenu();
                case 2 -> operatorMenu();
                case 3 -> runEVSmartAssistant();
                case 0 -> running = false;
                default -> System.out.println("Please choose 0, 1, 2 or 3.");
            }
        }
    }

    private void runEVSmartAssistant() {
        try {
            new EVChatbot(new AIServiceImpl(AIConfig.fromEnvironment()), in).run();
        } catch (AIServiceException e) {
            System.out.println("\nEV Assistant is unavailable: " + e.getMessage());
        }
    }

    private void driverMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- DRIVER MENU ---");
            System.out.println(" 1. Register driver");
            System.out.println(" 2. Register vehicle");
            System.out.println(" 3. Add supported connector to a vehicle");
            System.out.println(" 4. Top up wallet");
            System.out.println(" 5. Search chargers by city and connector");
            System.out.println(" 6. Reserve a charger");
            System.out.println(" 7. Confirm a reservation");
            System.out.println(" 8. Cancel a reservation");
            System.out.println(" 9. My reservations");
            System.out.println("10. Start charging session");
            System.out.println("11. End session and pay");
            System.out.println("12. My wallet and invoices");
            System.out.println(" 0. Back");
            int choice = in.readInt("Choose: ");
            if (choice == 0) {
                back = true;
                continue;
            }
            runAction(choice, () -> {
                switch (choice) {
                    case 1 -> registerDriver();
                    case 2 -> registerVehicle();
                    case 3 -> addVehicleConnector();
                    case 4 -> topUpWallet();
                    case 5 -> searchChargers();
                    case 6 -> reserveCharger();
                    case 7 -> confirmReservation();
                    case 8 -> cancelReservation();
                    case 9 -> showReservations();
                    case 10 -> startSession();
                    case 11 -> endSession();
                    case 12 -> showWalletAndInvoices();
                    default -> System.out.println("Please choose a number from the menu.");
                }
            });
        }
    }

    private void operatorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- STATION OPERATOR MENU ---");
            System.out.println(" 1. Add station");
            System.out.println(" 2. Update station");
            System.out.println(" 3. Remove station");
            System.out.println(" 4. View / search stations");
            System.out.println(" 5. Add charger");
            System.out.println(" 6. Update charger (power, rate, status)");
            System.out.println(" 7. Remove charger");
            System.out.println(" 8. View chargers of a station");
            System.out.println(" 9. Report R1: station utilisation");
            System.out.println("10. Report R2: revenue per city");
            System.out.println("11. Report R3: drivers ranked by energy");
            System.out.println("12. Export invoices to CSV");
            System.out.println(" 0. Back");
            int choice = in.readInt("Choose: ");
            if (choice == 0) {
                back = true;
                continue;
            }
            runAction(choice, () -> {
                switch (choice) {
                    case 1 -> addStation();
                    case 2 -> updateStation();
                    case 3 -> removeStation();
                    case 4 -> viewStations();
                    case 5 -> addCharger();
                    case 6 -> updateCharger();
                    case 7 -> removeCharger();
                    case 8 -> viewChargers();
                    case 9 -> reportUtilisation();
                    case 10 -> reportRevenue();
                    case 11 -> reportEnergyRanking();
                    case 12 -> exportInvoices();
                    default -> System.out.println("Please choose a number from the menu.");
                }
            });
        }
    }

    @FunctionalInterface
    private interface MenuAction {
        void run() throws EVChargingException;
    }

    /** One place that handles every error, so a bad input or broken rule never ends the program. */
    private void runAction(int choice, MenuAction action) {
        try {
            action.run();
        } catch (EVChargingException e) {
            System.out.println("\n  ! " + e.getMessage());
        } catch (NoSuchElementException e) {
            throw e; // keyboard closed: let main() exit cleanly
        } catch (RuntimeException e) {
            System.out.println("\n  ! Something unexpected went wrong (option " + choice + "): " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Driver actions (FR2 to FR5)
    // ------------------------------------------------------------------

    private void registerDriver() throws EVChargingException {
        Driver d = new Driver();
        d.setFullName(in.readText("Full name: "));
        d.setEmail(in.readText("Email: "));
        d.setPhone(in.readOptionalText("Phone (10 digits, optional): "));
        d.setWalletBalance(in.readDecimal("Opening wallet balance: "));
        int id = service.registerDriver(d);
        System.out.println("Registered. Your driver id is " + id);
    }

    private void registerVehicle() throws EVChargingException {
        Vehicle v = new Vehicle();
        v.setDriverId(in.readInt("Driver id: "));
        v.setRegistrationNo(in.readText("Registration number: "));
        v.setModel(in.readText("Model: "));
        int id = service.registerVehicle(v);
        System.out.println("Vehicle saved with id " + id + ". Now add its supported connectors (option 3).");
    }

    private void addVehicleConnector() throws EVChargingException {
        int vehicleId = in.readInt("Vehicle id: ");
        printConnectorTypes();
        int connectorId = in.readInt("Connector type id: ");
        service.addVehicleConnector(vehicleId, connectorId);
        System.out.println("Connector added to vehicle " + vehicleId);
    }

    private void topUpWallet() throws EVChargingException {
        int driverId = in.readInt("Driver id: ");
        service.addWalletBalance(driverId, in.readDecimal("Amount to add: "));
        System.out.println("New balance: Rs " + service.getDriver(driverId).getWalletBalance());
    }

    private void searchChargers() throws EVChargingException {
        String city = in.readText("City: ");
        printConnectorTypes();
        int connector = in.readInt("Connector type id (0 for any): ");
        List<ChargerSearchResult> results = service.searchChargers(city, connector == 0 ? null : connector);
        if (results.isEmpty()) {
            System.out.println("No chargers found.");
            return;
        }
        System.out.printf("%n%-4s %-22s %-11s %-14s %-8s %-9s %s%n",
                "ID", "Station", "City", "Connector", "kW", "Rs/kWh", "Status");
        for (ChargerSearchResult r : results) {
            System.out.printf("%-4d %-22s %-11s %-14s %-8s %-9s %s%n", r.getChargerId(), r.getStationName(),
                    r.getCity(), r.getConnectorType(), r.getPowerKw(), r.getRatePerKwh(), r.getStatus());
        }
    }

    private void reserveCharger() throws EVChargingException {
        int vehicleId = in.readInt("Vehicle id: ");
        int chargerId = in.readInt("Charger id: ");
        LocalDateTime start = in.readDateTime("Start time");
        LocalDateTime end = in.readDateTime("End time");
        int id = service.reserveCharger(vehicleId, chargerId, start, end);
        System.out.println("Reservation " + id + " created with status REQUESTED. Confirm it with option 7.");
    }

    private void confirmReservation() throws EVChargingException {
        service.confirmReservation(in.readInt("Reservation id: "));
        System.out.println("Reservation confirmed.");
    }

    private void cancelReservation() throws EVChargingException {
        service.cancelReservation(in.readInt("Reservation id: "));
        System.out.println("Reservation cancelled.");
    }

    private void showReservations() throws EVChargingException {
        List<Reservation> list = service.getReservationsByDriver(in.readInt("Driver id: "));
        if (list.isEmpty()) {
            System.out.println("No reservations yet.");
            return;
        }
        System.out.printf("%n%-5s %-8s %-8s %-17s %-17s %s%n", "ID", "Vehicle", "Charger", "Start", "End", "Status");
        for (Reservation r : list) {
            System.out.printf("%-5d %-8d %-8d %-17s %-17s %s%n", r.getReservationId(), r.getVehicleId(),
                    r.getChargerId(), r.getStartTime().format(ConsoleInput.DATE_TIME),
                    r.getEndTime().format(ConsoleInput.DATE_TIME), r.getStatus());
        }
    }

    private void startSession() throws EVChargingException {
        int id = service.startSession(in.readInt("Reservation id: "));
        System.out.println("Charging started. Session id: " + id);
    }

    private void endSession() throws EVChargingException {
        int sessionId = in.readInt("Session id: ");
        BigDecimal energy = in.readDecimal("Energy delivered (kWh): ");
        Invoice invoice = service.endSession(sessionId, energy);
        System.out.println("\nSession complete.");
        System.out.println("Invoice " + invoice.getInvoiceId() + ": " + energy + " kWh x Rs " + invoice.getRatePerKwh()
                + " = Rs " + invoice.getAmount() + " (deducted from wallet)");
    }

    private void showWalletAndInvoices() throws EVChargingException {
        int driverId = in.readInt("Driver id: ");
        Driver d = service.getDriver(driverId);
        System.out.println("\n" + d.getFullName() + " - wallet balance: Rs " + d.getWalletBalance());
        List<Invoice> invoices = service.getInvoicesByDriver(driverId);
        if (invoices.isEmpty()) {
            System.out.println("No invoices yet.");
            return;
        }
        System.out.printf("%n%-8s %-8s %-9s %-11s %s%n", "Invoice", "Session", "Rs/kWh", "Amount", "Issued");
        for (Invoice i : invoices) {
            System.out.printf("%-8d %-8d %-9s %-11s %s%n", i.getInvoiceId(), i.getSessionId(), i.getRatePerKwh(),
                    i.getAmount(), i.getIssuedAt().format(ConsoleInput.DATE_TIME));
        }
    }

    // ------------------------------------------------------------------
    // Operator actions (FR1 and reports)
    // ------------------------------------------------------------------

    private void addStation() throws EVChargingException {
        Station s = new Station();
        s.setStationName(in.readText("Station name: "));
        s.setCity(in.readText("City: "));
        s.setAddress(in.readOptionalText("Address (optional): "));
        System.out.println("Station added with id " + service.addStation(s));
    }

    private void updateStation() throws EVChargingException {
        Station s = service.getStation(in.readInt("Station id to update: "));
        System.out.println("Current: " + s.getStationName() + ", " + s.getCity() + " (press Enter to keep a value)");
        String name = in.readOptionalText("New name: ");
        String city = in.readOptionalText("New city: ");
        String address = in.readOptionalText("New address: ");
        if (!name.isEmpty()) {
            s.setStationName(name);
        }
        if (!city.isEmpty()) {
            s.setCity(city);
        }
        if (!address.isEmpty()) {
            s.setAddress(address);
        }
        service.updateStation(s);
        System.out.println("Station updated.");
    }

    private void removeStation() throws EVChargingException {
        service.removeStation(in.readInt("Station id to remove: "));
        System.out.println("Station removed.");
    }

    private void viewStations() throws EVChargingException {
        String city = in.readOptionalText("City to search (Enter for all): ");
        List<Station> stations = city.isEmpty() ? service.getAllStations() : service.searchStationsByCity(city);
        if (stations.isEmpty()) {
            System.out.println("No stations found.");
            return;
        }
        System.out.printf("%n%-4s %-24s %-12s %s%n", "ID", "Name", "City", "Address");
        for (Station s : stations) {
            System.out.printf("%-4d %-24s %-12s %s%n", s.getStationId(), s.getStationName(), s.getCity(),
                    s.getAddress() == null ? "" : s.getAddress());
        }
    }

    private void addCharger() throws EVChargingException {
        Charger c = new Charger();
        c.setStationId(in.readInt("Station id: "));
        printConnectorTypes();
        c.setConnectorTypeId(in.readInt("Connector type id: "));
        c.setPowerKw(in.readDecimal("Power (kW): "));
        c.setRatePerKwh(in.readDecimal("Rate per kWh (Rs): "));
        c.setStatus(readStatus());
        System.out.println("Charger added with id " + service.addCharger(c));
    }

    private void updateCharger() throws EVChargingException {
        Charger c = new Charger();
        c.setChargerId(in.readInt("Charger id to update: "));
        c.setPowerKw(in.readDecimal("New power (kW): "));
        c.setRatePerKwh(in.readDecimal("New rate per kWh (Rs): "));
        c.setStatus(readStatus());
        service.updateCharger(c);
        System.out.println("Charger updated.");
    }

    private void removeCharger() throws EVChargingException {
        service.removeCharger(in.readInt("Charger id to remove: "));
        System.out.println("Charger removed.");
    }

    private void viewChargers() throws EVChargingException {
        List<Charger> chargers = service.getChargersByStation(in.readInt("Station id: "));
        if (chargers.isEmpty()) {
            System.out.println("This station has no chargers yet.");
            return;
        }
        System.out.printf("%n%-4s %-10s %-8s %-9s %s%n", "ID", "Connector", "kW", "Rs/kWh", "Status");
        for (Charger c : chargers) {
            System.out.printf("%-4d %-10d %-8s %-9s %s%n", c.getChargerId(), c.getConnectorTypeId(), c.getPowerKw(),
                    c.getRatePerKwh(), c.getStatus());
        }
    }

    private void reportUtilisation() throws EVChargingException {
        LocalDate from = in.readDate("From date");
        LocalDate to = in.readDate("To date");
        List<StationUtilisation> rows = service.getStationUtilisation(from, to);
        System.out.printf("%nR1 - Station utilisation, %s to %s%n", from, to);
        System.out.printf("%-4s %-22s %-11s %-9s %-14s %s%n", "ID", "Station", "City", "Chargers", "Booked (min)", "Utilisation %");
        for (StationUtilisation r : rows) {
            System.out.printf("%-4d %-22s %-11s %-9d %-14d %s%n", r.stationId(), r.stationName(), r.city(),
                    r.chargerCount(), r.bookedMinutes(), r.utilisationPct());
        }
    }

    private void reportRevenue() throws EVChargingException {
        System.out.println("\nR2 - Revenue per city");
        System.out.printf("%-12s %-10s %s%n", "City", "Invoices", "Revenue (Rs)");
        for (CityRevenue r : service.getRevenueByCity()) {
            System.out.printf("%-12s %-10d %s%n", r.city(), r.invoiceCount(), r.revenue());
        }
    }

    private void reportEnergyRanking() throws EVChargingException {
        System.out.println("\nR3 - Drivers ranked by energy consumed");
        System.out.printf("%-5s %-4s %-20s %-9s %s%n", "Rank", "ID", "Driver", "Sessions", "Energy (kWh)");
        for (DriverEnergy r : service.getDriverEnergyRanking()) {
            System.out.printf("%-5d %-4d %-20s %-9d %s%n", r.rank(), r.driverId(), r.driverName(), r.sessions(),
                    r.totalEnergyKwh());
        }
    }

    private void exportInvoices() throws EVChargingException {
        Path file = Path.of("invoices.csv");
        try {
            InvoiceCsvWriter.write(file, service.getAllInvoices());
            System.out.println("Invoices written to " + file.toAbsolutePath());
        } catch (IOException e) {
            throw new EVChargingException("Could not write the CSV file: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------------
    // Small helpers
    // ------------------------------------------------------------------

    private void printConnectorTypes() throws EVChargingException {
        System.out.println("Connector types:");
        for (ConnectorType t : service.getAllConnectorTypes()) {
            System.out.println("  " + t.getConnectorTypeId() + " = " + t.getTypeName());
        }
    }

    private ChargerStatus readStatus() {
        while (true) {
            String text = in.readText("Status (AVAILABLE / MAINTENANCE): ").toUpperCase();
            try {
                return ChargerStatus.valueOf(text);
            } catch (IllegalArgumentException e) {
                System.out.println("  Type AVAILABLE or MAINTENANCE.");
            }
        }
    }
}
