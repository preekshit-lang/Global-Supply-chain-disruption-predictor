package service;

import java.util.ArrayList;
import java.util.List;
import model.warehousestock;

public class inventorymanager {
    private final ArrayList<warehousestock> stocks = new ArrayList<>();

    public synchronized void addStock(warehousestock stock) {
        if (stock != null) {
            stocks.add(stock);
        }
    }

    public synchronized void replaceAll(List<warehousestock> loaded) {
        stocks.clear();
        if (loaded != null) {
            stocks.addAll(loaded);
        }
    }

    public synchronized int getTotalAvailable(String materialName) {
        int total = 0;
        for (warehousestock ws : stocks) {
            if (ws.getname().equalsIgnoreCase(materialName)) {
                total += ws.getavailableunits();
            }
        }
        return total;
    }

    public synchronized int allocateBufferForDelay(String materialName, int neededUnits) {
        int remaining = neededUnits;
        int totalAllocated = 0;
        for (warehousestock ws : stocks) {
            if (ws.getname().equalsIgnoreCase(materialName) && remaining > 0) {
                int taken = ws.allocateUnits(remaining);
                totalAllocated += taken;
                remaining -= taken;
            }
        }
        return totalAllocated;
    }

    public synchronized boolean restock(String stockId, int units) {
        for (warehousestock ws : stocks) {
            if (ws.getid().equalsIgnoreCase(stockId)) {
                ws.restockUnits(units);
                return true;
            }
        }
        return false;
    }

    public synchronized ArrayList<warehousestock> getLowStockItems() {
        ArrayList<warehousestock> low = new ArrayList<>();
        for (warehousestock ws : stocks) {
            if (ws.isBelowThreshold()) {
                low.add(ws);
            }
        }
        return low;
    }

    public synchronized ArrayList<warehousestock> getAll() {
        return new ArrayList<>(stocks);
    }
}
