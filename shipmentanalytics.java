package service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.shipment;

public class shipmentanalytics {

    public int countTotalShipments(List<shipment> shipments) {
        return shipments.size();
    }

    public long countDelayedShipments(List<shipment> shipments) {
        long count = 0;
        for (shipment s : shipments) {
            if (s.getdelaydays() > 0 || shipment.delayed.equalsIgnoreCase(s.getstatus())) {
                count++;
            }
        }
        return count;
    }

    public int getTotalDelayedUnits(List<shipment> shipments) {
        int totalUnits = 0;
        for (shipment s : shipments) {
            if (s.getdelaydays() > 0) {
                totalUnits += s.getquantity();
            }
        }
        return totalUnits;
    }

    public double getAverageDelayDays(List<shipment> shipments) {
        int totalDays = 0;
        int delayedCount = 0;
        for (shipment s : shipments) {
            if (s.getdelaydays() > 0) {
                totalDays += s.getdelaydays();
                delayedCount++;
            }
        }
        if (delayedCount == 0) {
            return 0.0;
        }
        return (double) totalDays / delayedCount;
    }

    public double getOnTimeDeliveryRate(List<shipment> shipments) {
        if (shipments.isEmpty()) {
            return 100.0;
        }
        int onTime = 0;
        for (shipment s : shipments) {
            if (s.getdelaydays() == 0) {
                onTime++;
            }
        }
        return (onTime * 100.0) / shipments.size();
    }

    public Map<String, Long> getShipmentsByStatus(List<shipment> shipments) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (shipment s : shipments) {
            String key = s.getstatus().toUpperCase();
            counts.put(key, counts.getOrDefault(key, 0L) + 1L);
        }
        return counts;
    }
}
