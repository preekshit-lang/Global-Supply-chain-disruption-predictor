package service;

import java.util.ArrayList;
import model.*;
import util.auditlogger;
import util.consoleformatter;
import util.datastorage;
import util.impactcalculator;
import util.riskscorer;

public class disruptionsimulator {
    private final orderfulfillmentservice fulfillmentService = new orderfulfillmentservice();

    public void runScenario(disruptionevent event,
                            shipmenttracker tracker,
                            supplierdirectory suppliers,
                            inventorymanager inventory,
                            ArrayList<finishedproduct> products,
                            ArrayList<customerorder> orders,
                            ArrayList<shippingport> ports,
                            routeplanner planner,
                            ArrayList<delayalert> alerts,
                            ArrayList<delaycostrecord> costRecords,
                            ArrayList<mitigationaction> actions) {
        consoleformatter.title("Delay Impact Result");
        boolean anyAffected = false;

        boolean portBusy = false;
        for (shippingport p : ports) {
            if (p.isCongested()) {
                portBusy = true;
                break;
            }
        }

        for (shipment s : tracker.getall()) {
            boolean matchId = s.getid().equalsIgnoreCase(event.gettargetid());
            boolean matchRoute = s.getrouteid().equalsIgnoreCase(event.gettargetid());
            boolean matchSup = s.getsupplierid().equalsIgnoreCase(event.gettargetid());

            if (matchId || matchRoute || matchSup) {
                anyAffected = true;

                // 1. Add delay and update supplier reliability
                s.adddelay(event.getextradays(), event.getname());
                tracker.recordCheckpoint(s.getid(), "Delay Point",
                        "+" + event.getextradays() + "d: " + event.getname());
                suppliers.recordSupplierDisruption(s.getsupplierid(), event.getextradays());

                // 2. Calculate contract fine (SLA penalty)
                shippingroute route = planner.get(s.getrouteid());
                double baseCost = route != null ? route.getcost() : 150000.0;
                suppliercontract contract = suppliers.getContractForSupplier(s.getsupplierid());
                double slaPenalty = (contract != null)
                        ? contract.calculateSlaPenalty(baseCost, s.getdelaydays())
                        : impactcalculator.calculateextracost(baseCost, s.getdelaydays());

                // 3. Check warehouse stock buffer and customer orders
                int netLostUnits = fulfillmentService.evaluateDownstreamImpact(
                        s.getname(), s.getdelaydays(), products, orders, inventory);
                double productionLossCost = netLostUnits * 1200.0;

                // 4. Calculate risk score (0-100)
                int availableStock = inventory.getTotalAvailable(s.getname());
                int score = riskscorer.calculateRiskScore(s.getdelaydays(), portBusy, availableStock, s.getquantity());
                String level = riskscorer.classifyRisk(score);

                // 5. Save alert, cost record, and suggested fix
                costRecords.add(new delaycostrecord("cst-" + (costRecords.size() + 101),
                        event.getname(), s.getid(), baseCost, slaPenalty, productionLossCost));

                String alertMsg = "+" + s.getdelaydays() + "d (" + event.getname() + ") | fine: Rs. "
                        + String.format("%.0f", slaPenalty) + " | risk: " + score + "/100";
                alerts.add(new delayalert("alt-" + (alerts.size() + 101), event.getname(), s.getid(), level, alertMsg));

                String step = score >= 70
                        ? "Use Option 8 (Check Faster Route) for " + s.getid()
                        : "Watch stock & inform supplier " + s.getsupplierid();
                actions.add(new mitigationaction("act-" + (actions.size() + 101),
                        event.getid(), s.getid(), step, slaPenalty + productionLossCost));

                consoleformatter.row("Shipment : " + s.getid() + " (" + s.getname() + ") | delay: +" + s.getdelaydays() + "d");
                consoleformatter.row("Risk     : " + score + "/100 [" + level + "] | Fine: Rs. " + String.format("%.0f", slaPenalty));
                consoleformatter.line();
            }
        }

        if (!anyAffected) {
            consoleformatter.error("No shipments matched target ID: " + event.gettargetid());
            consoleformatter.line();
        } else {
            datastorage.saveShipments(tracker.getall());
            datastorage.saveAlerts(alerts);
            datastorage.saveStock(inventory.getAll());
            auditlogger.log("DISRUPTION", "Event '" + event.getname() + "' applied to " + event.gettargetid());
        }
    }
}
