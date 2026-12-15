package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import model.delaycostrecord;
import model.rerouteoption;
import model.shipment;
import model.shippingroute;
import util.auditlogger;
import util.datastorage;
import util.impactcalculator;

public class breakevenadvisor {

    public List<rerouteoption> evaluateOptions(shipment delayedShipment,
                                               routeplanner planner,
                                               List<delaycostrecord> costRecords) {
        ArrayList<rerouteoption> options = new ArrayList<>();
        shippingroute currentRoute = planner.get(delayedShipment.getrouteid());
        if (currentRoute == null) {
            return options;
        }

        int currentTotalDays = delayedShipment.gettotaldays();
        double currentCost = planner.getEffectiveRouteCost(currentRoute, false);

        // Find total delay loss recorded for this shipment
        double totalLoss = 0.0;
        for (delaycostrecord record : costRecords) {
            if (record.getshipmentid().equalsIgnoreCase(delayedShipment.getid())) {
                totalLoss += record.getTotalExposure();
            }
        }
        if (totalLoss <= 0) {
            int delayDays = Math.max(1, delayedShipment.getdelaydays());
            totalLoss = impactcalculator.calculateextracost(currentCost, delayDays);
        }

        // Check every faster alternative route
        for (shippingroute alt : planner.getall()) {
            if (alt.getid().equalsIgnoreCase(currentRoute.getid())) {
                continue;
            }
            if (alt.getdays() >= currentTotalDays) {
                continue;
            }

            int daysSaved = currentTotalDays - alt.getdays();
            double urgentAltCost = planner.getEffectiveRouteCost(alt, true);
            double switchCost = Math.max(0.0, urgentAltCost - currentCost);

            int delayDays = Math.max(1, delayedShipment.getdelaydays());
            double savedPart = Math.min(1.0, (double) daysSaved / delayDays);
            double avoidedLoss = totalLoss * savedPart;

            options.add(new rerouteoption(
                    delayedShipment.getid(),
                    currentRoute.getid(),
                    alt.getid(),
                    daysSaved,
                    switchCost,
                    avoidedLoss));
        }

        // Put the highest net savings option first
        Collections.sort(options, new Comparator<rerouteoption>() {
            @Override
            public int compare(rerouteoption a, rerouteoption b) {
                return Double.compare(b.getNetSavings(), a.getNetSavings());
            }
        });

        return options;
    }

    public Optional<rerouteoption> getBestRecommendation(shipment delayedShipment,
                                                         routeplanner planner,
                                                         List<delaycostrecord> costRecords) {
        List<rerouteoption> options = evaluateOptions(delayedShipment, planner, costRecords);
        if (options.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(options.get(0));
    }

    public boolean executeReroute(shipment target, rerouteoption option,
                                  routeplanner planner, shipmenttracker tracker) {
        shippingroute newRoute = planner.get(option.getNewRouteId());
        if (target == null || newRoute == null) {
            return false;
        }
        target.applyReroute(newRoute.getid(), newRoute.getdays());
        tracker.recordCheckpoint(target.getid(), newRoute.getorigin(),
                "Switched " + option.getOldRouteId() + " -> " + newRoute.getid());
        datastorage.saveShipments(tracker.getall());
        auditlogger.log("REROUTE", "Shipment " + target.getid() + " switched "
                + option.getOldRouteId() + " -> " + newRoute.getid()
                + " (net savings: Rs. " + String.format("%.0f", option.getNetSavings()) + ")");
        return true;
    }
}
