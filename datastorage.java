package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.delayalert;
import model.shipment;
import model.warehousestock;

public class datastorage {
    private static final String DATA_DIR = "data";
    private static final String SHIPMENTS_FILE = DATA_DIR + "/shipments.csv";
    private static final String ALERTS_FILE = DATA_DIR + "/alerts.csv";
    private static final String STOCK_FILE = DATA_DIR + "/stock.csv";

    private static void ensureDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static void saveShipments(List<shipment> shipments) {
        ensureDir();
        // Save via JDBC if database driver is connected
        dbmanager.saveShipmentsToDb(shipments);

        // Also keep CSV file synced as local backup
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SHIPMENTS_FILE))) {
            for (shipment s : shipments) {
                writer.write(s.toCsvRow());
                writer.newLine();
            }
        } catch (IOException e) {
            consoleformatter.error("Failed to save shipments: " + e.getMessage());
        }
    }

    public static ArrayList<shipment> loadShipments() {
        // Try loading from JDBC database first
        ArrayList<shipment> dbList = dbmanager.loadShipmentsFromDb();
        if (!dbList.isEmpty()) {
            return dbList;
        }

        // Fall back to local CSV file
        ArrayList<shipment> list = new ArrayList<>();
        File file = new File(SHIPMENTS_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    shipment s = shipment.fromCsvRow(line);
                    if (s != null) list.add(s);
                }
            }
        } catch (IOException | NumberFormatException e) {
            consoleformatter.error("Failed to load saved shipments: " + e.getMessage());
        }
        return list;
    }

    public static void saveAlerts(List<delayalert> alerts) {
        ensureDir();
        // Save via JDBC if database driver is connected
        dbmanager.saveAlertsToDb(alerts);

        // Also keep CSV file synced
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ALERTS_FILE))) {
            for (delayalert a : alerts) {
                writer.write(a.getid() + "," + a.getname() + "," + a.getshipmentid() + "," + a.getSeverity() + "," + a.getmessage());
                writer.newLine();
            }
        } catch (IOException e) {
            consoleformatter.error("Failed to save alerts: " + e.getMessage());
        }
    }

    public static void saveStock(List<warehousestock> stocks) {
        ensureDir();
        // Save via JDBC if database driver is connected
        dbmanager.saveStockToDb(stocks);

        // Also keep CSV file synced
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STOCK_FILE))) {
            for (warehousestock ws : stocks) {
                writer.write(ws.toCsvRow());
                writer.newLine();
            }
        } catch (IOException e) {
            consoleformatter.error("Failed to save stock: " + e.getMessage());
        }
    }

    public static ArrayList<warehousestock> loadStock() {
        // Try loading from JDBC database first
        ArrayList<warehousestock> dbList = dbmanager.loadStockFromDb();
        if (!dbList.isEmpty()) {
            return dbList;
        }

        // Fall back to local CSV file
        ArrayList<warehousestock> list = new ArrayList<>();
        File file = new File(STOCK_FILE);
        if (!file.exists()) return list;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    warehousestock ws = warehousestock.fromCsvRow(line);
                    if (ws != null) list.add(ws);
                }
            }
        } catch (IOException | NumberFormatException e) {
            consoleformatter.error("Failed to load stock: " + e.getMessage());
        }
        return list;
    }
}
