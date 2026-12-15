package service;

import java.util.Comparator;
import model.shippingroute;

public class routetimesorter implements Comparator<shippingroute> {
    @Override
    public int compare(shippingroute r1, shippingroute r2) {
        int dayCompare = Integer.compare(r1.getdays(), r2.getdays());
        if (dayCompare != 0) {
            return dayCompare;
        }
        return Double.compare(r1.getcost(), r2.getcost());
    }

    public int calculateDaysSaved(shippingroute slower, shippingroute faster) {
        if (slower == null || faster == null) {
            return 0;
        }
        return Math.max(0, slower.getdays() - faster.getdays());
    }
}
