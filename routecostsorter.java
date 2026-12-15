package service;

import java.util.Comparator;
import model.shippingroute;

public class routecostsorter implements Comparator<shippingroute> {
    @Override
    public int compare(shippingroute r1, shippingroute r2) {
        int costCompare = Double.compare(r1.getcost(), r2.getcost());
        if (costCompare != 0) {
            return costCompare;
        }
        return Integer.compare(r1.getdays(), r2.getdays());
    }

    public double getCostPerTransitDay(shippingroute route) {
        if (route == null || route.getdays() <= 0) {
            return 0.0;
        }
        return route.getcost() / route.getdays();
    }
}
