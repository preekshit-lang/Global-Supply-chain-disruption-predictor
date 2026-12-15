import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import model.*;
import service.*;
import util.*;

public class main {
    private static final supplierdirectory suppliers = new supplierdirectory();
    private static final shipmenttracker tracker = new shipmenttracker();
    private static final routeplanner planner = new routeplanner();
    private static final inventorymanager inventory = new inventorymanager();
    private static final disruptionsimulator simulator = new disruptionsimulator();
    private static final breakevenadvisor advisor = new breakevenadvisor();
    private static final shipmentanalytics analytics = new shipmentanalytics();

    private static final ArrayList<rawmaterial> materials = new ArrayList<>();
    private static final ArrayList<warehouse> warehouses = new ArrayList<>();
    private static final ArrayList<shippingport> ports = new ArrayList<>();
    private static final ArrayList<cargocarrier> carriers = new ArrayList<>();
    private static final ArrayList<finishedproduct> products = new ArrayList<>();
    private static final ArrayList<customerorder> orders = new ArrayList<>();
    private static final ArrayList<delayalert> alerts = new ArrayList<>();
    private static final ArrayList<delaycostrecord> costRecords = new ArrayList<>();
    private static final ArrayList<mitigationaction> mitigationActions = new ArrayList<>();

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        initializeSystemData();

        riskmonitorthread monitor = new riskmonitorthread(tracker, inventory);
        monitor.startDaemon();
        auditlogger.log("STARTUP", "Supply Chain Disruption Predictor v2.0 started.");

        while (true) {
            printMainMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        viewShipmentsAndCheckpoints(in);
                        break;
                    case "2":
                        registerNewShipment(in);
                        break;
                    case "3":
                        updateShipmentStatus(in);
                        break;
                    case "4":
                        simulateDisruption(in);
                        break;
                    case "5":
                        compareAndFilterRoutes(in);
                        break;
                    case "6":
                        viewAlertsCostsAndMitigations();
                        break;
                    case "7":
                        viewInfrastructureAndStock(in);
                        break;
                    case "8":
                        runBreakEvenAutoRerouting(in);
                        break;
                    case "9":
                        showLiveAnalyticsAndExportReport();
                        break;
                    case "0":
                        monitor.stopMonitor();
                        datastorage.saveShipments(tracker.getall());
                        datastorage.saveStock(inventory.getAll());
                        auditlogger.log("SHUTDOWN", "Closed cleanly after " + monitor.getScanCycles() + " monitor scans.");
                        consoleformatter.success("All saved! Program closed safely.");
                        in.close();
                        return;
                    default:
                        consoleformatter.error("Please choose a number from 0 to 9.");
                }
            } catch (supplychainexception ex) {
                consoleformatter.error("[" + ex.getErrorCode() + "] " + ex.getMessage());
            } catch (Exception ex) {
                consoleformatter.error("Input error: " + ex.getMessage());
            }
        }
    }

    private static void printMainMenu() {
        consoleformatter.header("Supply Chain Disruption Predictor v2.0");
        consoleformatter.row("1. View Shipments & Stops      2. Add New Shipment");
        consoleformatter.row("3. Update Shipment Status      4. Test a Delay / Disruption");
        consoleformatter.row("5. Compare Routes & Costs      6. Alerts, Costs & Fixes");
        consoleformatter.row("7. Suppliers, Ports & Stock    8. Check Faster Route");
        consoleformatter.row("9. Summary & Save Report       0. Save & Exit");
        consoleformatter.line();
        consoleformatter.prompt("Choose an option (0-9): ");
    }

    private static void initializeSystemData() {
        // Suppliers and simple delay contracts
        suppliers.add(new supplier("sup-01", "Japan Parts", "Japan", true, 96));
        suppliers.add(new supplier("sup-02", "Germany Metals", "Germany", true, 92));
        suppliers.add(new supplier("sup-03", "Taiwan Chips", "Taiwan", false, 64));
        suppliers.addContract(new suppliercontract("ct-01", "sup-01", 2, 5.0));
        suppliers.addContract(new suppliercontract("ct-02", "sup-02", 1, 7.5));

        // Raw materials
        materials.add(new rawmaterial("mat-01", "car engines", "Powertrain", 45000.0, 50));
        materials.add(new rawmaterial("mat-02", "microchips", "Electronics", 1200.0, 200));
        materials.add(new rawmaterial("mat-03", "steel plates", "Chassis", 3500.0, 100));

        // Warehouse, ports, and carriers
        warehouse wh1 = new warehouse("wh-01", "London Hub", "London", 2000);
        wh1.setCurrentLoad(920);
        warehouses.add(wh1);

        ports.add(new shippingport("prt-01", "Tokyo Port", "Japan", "open"));
        ports.add(new shippingport("prt-02", "Rotterdam Port", "Netherlands", "busy"));
        ports.add(new shippingport("prt-03", "London Port", "UK", "open"));

        carriers.add(new cargocarrier("car-01", "Maersk Sea", "sea", 5000));
        carriers.add(new cargocarrier("car-02", "DHL Air", "air", 800));

        // Freight tariffs and shipping routes
        planner.addTariff(new freighttariff("trf-sea", "sea", 4.0, 1.25));
        planner.addTariff(new freighttariff("trf-air", "air", 8.5, 1.40));
        planner.add(new shippingroute("rte-a", "Sea Route A", "Tokyo", "London", "sea", 18, 200000));
        planner.add(new shippingroute("rte-b", "Sea Route B", "Hamburg", "London", "sea", 14, 150000));
        planner.add(new shippingroute("rte-c", "Air Route C", "Tokyo", "London", "air", 6, 320000));

        // Products and customer orders
        products.add(new finishedproduct("prd-01", "Sedan Car", "car engines", 20, 1800000));
        products.add(new finishedproduct("prd-02", "Control Chip", "microchips", 120, 15000));
        orders.add(new customerorder("ord-01", "UK Car Order", "prd-01", 150, 22));
        orders.add(new customerorder("ord-02", "UK Chip Order", "prd-02", 600, 18));

        // Load saved stock or create starter stock
        ArrayList<warehousestock> savedStock = datastorage.loadStock();
        if (!savedStock.isEmpty()) {
            inventory.replaceAll(savedStock);
        } else {
            inventory.addStock(new warehousestock("stk-01", "car engines", "wh-01", 120, 100));
            inventory.addStock(new warehousestock("stk-02", "microchips", "wh-01", 800, 300));
            datastorage.saveStock(inventory.getAll());
        }

        // Load saved shipments or create starter shipments
        ArrayList<shipment> savedShipments = datastorage.loadShipments();
        if (!savedShipments.isEmpty()) {
            tracker.loadExisting(savedShipments);
        } else {
            try {
                shipment s1 = new shipment("shp-101", "car engines", "sup-01", 200, "rte-a", 18);
                s1.updatestatus(shipment.in_transit);
                tracker.add(s1, suppliers);

                shipment s2 = new shipment("shp-102", "microchips", "sup-02", 500, "rte-b", 14);
                tracker.add(s2, suppliers);
                datastorage.saveShipments(tracker.getall());
            } catch (supplychainexception ignored) {
            }
        }
    }

    private static void viewShipmentsAndCheckpoints(Scanner in) {
        consoleformatter.title("Active Shipments");
        for (shipment s : tracker.getSortedByDelay()) {
            consoleformatter.row(s.toString());
        }
        consoleformatter.line();
        consoleformatter.prompt("Shipment ID for stops (or press Enter): ");
        String id = in.nextLine().trim();
        if (!id.isEmpty()) {
            ArrayList<shipmentcheckpoint> cps = tracker.getCheckpointsFor(id);
            if (cps.isEmpty()) {
                consoleformatter.error("No stops found for " + id);
            } else {
                consoleformatter.title("Stops for " + id);
                for (shipmentcheckpoint cp : cps) {
                    consoleformatter.row(cp.getSummary());
                }
                consoleformatter.line();
            }
        }
    }

    private static void registerNewShipment(Scanner in) throws supplychainexception {
        consoleformatter.title("Add New Shipment");
        consoleformatter.prompt("Shipment ID (e.g. shp-103): ");
        String id = inputvalidator.requireNonEmpty(in.nextLine(), "Shipment ID");

        consoleformatter.prompt("Material (e.g. steel plates): ");
        String material = inputvalidator.requireNonEmpty(in.nextLine(), "Material");

        consoleformatter.prompt("Supplier ID (e.g. sup-01): ");
        String supId = inputvalidator.requireNonEmpty(in.nextLine(), "Supplier ID");

        consoleformatter.prompt("Quantity (units): ");
        int qty = inputvalidator.parsePositiveInt(in.nextLine(), "Quantity");

        consoleformatter.prompt("Route ID (rte-a / rte-b / rte-c): ");
        String routeId = inputvalidator.requireNonEmpty(in.nextLine(), "Route ID");
        shippingroute route = planner.get(routeId);
        if (route == null) {
            throw new supplychainexception("ROUTE_NOT_FOUND", "Unknown route ID: " + routeId);
        }

        shipment s = new shipment(id, material, supId, qty, route.getid(), route.getdays());
        tracker.add(s, suppliers);
        datastorage.saveShipments(tracker.getall());
        auditlogger.log("SHIPMENT", "Added " + id + " (" + material + ", " + qty + " units) on " + route.getid());
        consoleformatter.success("Added " + id + " | expected days: " + route.getdays());
        consoleformatter.line();
    }

    private static void updateShipmentStatus(Scanner in) throws supplychainexception {
        consoleformatter.title("Update Shipment Status");
        consoleformatter.prompt("Shipment ID: ");
        String id = inputvalidator.requireNonEmpty(in.nextLine(), "Shipment ID");
        shipment s = tracker.find(id);
        if (s == null) {
            throw new supplychainexception("NOT_FOUND", "Shipment not found: " + id);
        }

        consoleformatter.prompt("New status (ordered / in_transit / delayed / delivered): ");
        String status = inputvalidator.requireNonEmpty(in.nextLine(), "Status");
        if (!inputvalidator.isvalidstatus(status)) {
            throw new supplychainexception("INVALID_STATUS", "Invalid status: " + status);
        }

        s.updatestatus(status);
        tracker.recordCheckpoint(s.getid(), "Control Desk", "Status changed to " + status.toUpperCase());
        datastorage.saveShipments(tracker.getall());
        auditlogger.log("STATUS", "Shipment " + id + " -> " + status);
        consoleformatter.success("Shipment " + id + " is now " + status.toUpperCase());
        consoleformatter.line();
    }

    private static void simulateDisruption(Scanner in) throws supplychainexception {
        consoleformatter.title("Test a Delay / Disruption");
        consoleformatter.prompt("What happened? (e.g. Storm): ");
        String reason = inputvalidator.requireNonEmpty(in.nextLine(), "Reason");

        consoleformatter.prompt("Target ID (shipment / route / supplier): ");
        String target = inputvalidator.requireNonEmpty(in.nextLine(), "Target ID");

        consoleformatter.prompt("Extra delay days: ");
        int days = inputvalidator.parsePositiveInt(in.nextLine(), "Extra Delay Days");

        disruptionevent event = new disruptionevent("evt-" + (alerts.size() + 101), reason, target, days);
        simulator.runScenario(event, tracker, suppliers, inventory, products, orders,
                ports, planner, alerts, costRecords, mitigationActions);
    }

    private static void compareAndFilterRoutes(Scanner in) throws supplychainexception {
        consoleformatter.title("Compare Routes & Costs");
        consoleformatter.row("1. Fastest First     2. Cheapest First");
        consoleformatter.row("3. Filter by Max Budget & Max Days");
        consoleformatter.line();
        consoleformatter.prompt("Choose 1, 2, or 3: ");
        String mode = in.nextLine().trim();

        if (mode.equals("1") || mode.equals("2")) {
            ArrayList<shippingroute> sorted = planner.getSortedRoutes(mode.equals("2"));
            for (shippingroute r : sorted) {
                double eff = planner.getEffectiveRouteCost(r, false);
                consoleformatter.row(r.getid() + " " + r.getname() + " | " + r.getdays()
                        + "d | final: Rs. " + String.format("%.0f", eff));
            }
            consoleformatter.line();
        } else if (mode.equals("3")) {
            consoleformatter.prompt("Max Budget (Rs.): ");
            double budget = inputvalidator.parsePositiveDouble(in.nextLine(), "Max Budget");
            consoleformatter.prompt("Max Transit Days: ");
            int maxDays = inputvalidator.parsePositiveInt(in.nextLine(), "Max Transit Days");

            ArrayList<shippingroute> matched = planner.filterByBudgetAndDays(budget, maxDays);
            if (matched.isEmpty()) {
                consoleformatter.warn("No routes fit Rs. " + String.format("%.0f", budget) + " and " + maxDays + " days.");
            } else {
                for (shippingroute r : matched) {
                    consoleformatter.row(r.toString());
                }
            }
            consoleformatter.line();
        } else {
            consoleformatter.error("Please choose 1, 2, or 3.");
        }
    }

    private static void viewAlertsCostsAndMitigations() {
        consoleformatter.title("Alerts, Costs & Fixes");
        if (alerts.isEmpty()) {
            consoleformatter.row("No alerts yet. Try option 4 first.");
        } else {
            for (delayalert a : alerts) consoleformatter.row(a.toString());
            consoleformatter.line();
            for (delaycostrecord c : costRecords) consoleformatter.row(c.toString());
            consoleformatter.line();
            for (mitigationaction m : mitigationActions) consoleformatter.row(m.toString());
        }
        consoleformatter.line();
    }

    private static void viewInfrastructureAndStock(Scanner in) throws supplychainexception {
        consoleformatter.title("Suppliers, Ports & Stock");
        for (supplier s : suppliers.getAllSuppliers()) consoleformatter.row(s.toString());
        consoleformatter.line();
        for (suppliercontract c : suppliers.getAllContracts()) consoleformatter.row(c.toString());
        consoleformatter.line();
        for (shippingport p : ports) consoleformatter.row(p.toString());
        consoleformatter.line();
        for (warehousestock ws : inventory.getAll()) consoleformatter.row(ws.toString());
        consoleformatter.line();

        consoleformatter.prompt("Restock item? Enter stock ID (or Enter): ");
        String stockId = in.nextLine().trim();
        if (!stockId.isEmpty()) {
            consoleformatter.prompt("Units to add: ");
            int addUnits = inputvalidator.parsePositiveInt(in.nextLine(), "Restock Units");
            if (inventory.restock(stockId, addUnits)) {
                datastorage.saveStock(inventory.getAll());
                auditlogger.log("RESTOCK", "Added " + addUnits + " units to " + stockId);
                consoleformatter.success("Added +" + addUnits + " units to " + stockId + ".");
                consoleformatter.line();
            } else {
                consoleformatter.error("Stock ID not found: " + stockId);
            }
        }
    }

    private static void runBreakEvenAutoRerouting(Scanner in) throws supplychainexception {
        consoleformatter.title("Check Faster Route");
        ArrayList<shipment> delayed = tracker.getDelayedShipments();
        if (delayed.isEmpty()) {
            consoleformatter.row("All shipments are on schedule right now.");
            consoleformatter.line();
            return;
        }

        for (shipment s : delayed) {
            consoleformatter.row("Delayed: " + s.toString());
        }
        consoleformatter.line();
        consoleformatter.prompt("Enter delayed Shipment ID: ");
        String id = inputvalidator.requireNonEmpty(in.nextLine(), "Shipment ID");
        shipment target = tracker.find(id);
        if (target == null) {
            throw new supplychainexception("NOT_FOUND", "Shipment not found: " + id);
        }

        List<rerouteoption> options = advisor.evaluateOptions(target, planner, costRecords);
        if (options.isEmpty()) {
            consoleformatter.warn("No faster routes available for " + target.getrouteid());
            consoleformatter.line();
            return;
        }

        for (rerouteoption opt : options) {
            consoleformatter.row(opt.getSummary());
        }
        consoleformatter.line();

        Optional<rerouteoption> bestOpt = advisor.getBestRecommendation(target, planner, costRecords);
        if (bestOpt.isPresent()) {
            rerouteoption best = bestOpt.get();
            consoleformatter.prompt("Switch to " + best.getNewRouteId() + "? (y/n): ");
            String confirm = in.nextLine().trim();
            if (confirm.equalsIgnoreCase("y")) {
                advisor.executeReroute(target, best, planner, tracker);
                for (mitigationaction m : mitigationActions) {
                    if (m.getShipmentId().equalsIgnoreCase(target.getid())) {
                        m.markExecuted();
                    }
                }
                consoleformatter.success("Switched " + target.getid() + " to " + best.getNewRouteId() + "!");
                consoleformatter.line();
            }
        }
    }

    private static void showLiveAnalyticsAndExportReport() throws supplychainexception {
        consoleformatter.title("Summary & Save Report");
        ArrayList<shipment> all = tracker.getall();
        consoleformatter.row("Total Shipments  : " + analytics.countTotalShipments(all));
        consoleformatter.row("Delayed Shipments: " + analytics.countDelayedShipments(all));
        consoleformatter.row("Delayed Units    : " + analytics.getTotalDelayedUnits(all));
        consoleformatter.row("Avg Delay Days   : " + String.format("%.1f days", analytics.getAverageDelayDays(all)));
        consoleformatter.row("On-Time Rate     : " + String.format("%.1f%%", analytics.getOnTimeDeliveryRate(all)));

        Map<String, Long> byStatus = analytics.getShipmentsByStatus(all);
        consoleformatter.row("Status Counts    : " + byStatus.toString());
        consoleformatter.line();

        String path = reportexporter.exportExecutiveReport(all, alerts, costRecords, mitigationActions);
        consoleformatter.success("Report saved to " + path);
        consoleformatter.line();
    }
}
