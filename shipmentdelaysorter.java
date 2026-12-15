package service;

import java.util.Comparator;
import model.shipment;

public class shipmentdelaysorter implements Comparator<shipment> {
    @Override
    public int compare(shipment s1, shipment s2) {
        int delayCompare = Integer.compare(s2.getdelaydays(), s1.getdelaydays());
        if (delayCompare != 0) {
            return delayCompare;
        }
        return Integer.compare(s2.getquantity(), s1.getquantity());
    }

    public boolean isCriticallyDelayed(shipment s) {
        return s != null && s.getdelaydays() >= 4;
    }
}
