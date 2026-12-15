package service;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import model.shipment;
import model.warehousestock;

public class riskmonitorthread implements Runnable {
    private final shipmenttracker tracker;
    private final inventorymanager inventory;
    private volatile boolean running = true;
    private int scanCycles = 0;

    public riskmonitorthread(shipmenttracker tracker, inventorymanager inventory) {
        this.tracker = tracker;
        this.inventory = inventory;
    }

    public Thread startDaemon() {
        Thread thread = new Thread(this, "supply-risk-monitor");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    public void stopMonitor() {
        running = false;
    }

    public int getScanCycles() {
        return scanCycles;
    }

    @Override
    public void run() {
        while (running) {
            try {
                performScan();
                Thread.sleep(15000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void performScan() {
        scanCycles++;
        ArrayList<shipment> delayed = tracker.getDelayedShipments();
        ArrayList<warehousestock> lowStocks = inventory.getLowStockItems();

        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();

        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (BufferedWriter out = new BufferedWriter(new FileWriter("data/monitor.log", true))) {
            out.write("[" + ts + "] Scan #" + scanCycles
                    + " | delayed_shipments=" + delayed.size()
                    + " | low_stock_alerts=" + lowStocks.size());
            out.newLine();
        } catch (IOException ignored) {
        }
    }
}
