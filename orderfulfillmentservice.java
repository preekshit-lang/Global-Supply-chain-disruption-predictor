package service;

import java.util.ArrayList;
import model.customerorder;
import model.finishedproduct;
import util.consoleformatter;
import util.impactcalculator;

public class orderfulfillmentservice {

    public int evaluateDownstreamImpact(String materialName, int delayDays,
                                        ArrayList<finishedproduct> products,
                                        ArrayList<customerorder> orders,
                                        inventorymanager inventory) {
        int totalUncoveredUnits = 0;

        for (finishedproduct p : products) {
            if (p.getrequiredmaterial().equalsIgnoreCase(materialName)) {
                int neededUnits = impactcalculator.calculatelostunits(p.getdailyoutput(), delayDays);
                int fromBuffer = inventory.allocateBufferForDelay(materialName, neededUnits);
                int gapUnits = Math.max(0, neededUnits - fromBuffer);
                totalUncoveredUnits += gapUnits;

                consoleformatter.row("Product  : " + p.getname() + " | need " + neededUnits + "u | stock used " + fromBuffer + "u");

                for (customerorder o : orders) {
                    if (o.getproductid().equalsIgnoreCase(p.getid())) {
                        if (gapUnits == 0) {
                            o.setFulfillmentStatus("SAFE");
                            consoleformatter.row("Order    : " + o.getid() + " (" + o.getname() + ") -> SAFE (stock covered)");
                        } else {
                            o.setFulfillmentStatus("AT_RISK");
                            consoleformatter.row("Order    : " + o.getid() + " (" + o.getname() + ") -> AT RISK (short " + gapUnits + "u)");
                        }
                    }
                }
            }
        }
        return totalUncoveredUnits;
    }
}
