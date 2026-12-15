package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import model.freighttariff;
import model.shippingroute;

public class routeplanner {
    private final ArrayList<shippingroute> routes = new ArrayList<>();
    private final HashMap<String, freighttariff> tariffs = new HashMap<>();

    public void add(shippingroute r) {
        if (r != null) {
            routes.add(r);
        }
    }

    public void addTariff(freighttariff t) {
        if (t != null) {
            tariffs.put(t.getMode().toLowerCase(), t);
        }
    }

    public double getEffectiveRouteCost(shippingroute route, boolean urgentExpress) {
        freighttariff tariff = tariffs.get(route.getMode().toLowerCase());
        if (tariff == null) {
            return route.getcost();
        }
        return tariff.computeAdjustedCost(route.getcost(), urgentExpress);
    }

    public ArrayList<shippingroute> filterByBudgetAndDays(double maxBudget, int maxDays) {
        ArrayList<shippingroute> result = new ArrayList<>();
        for (shippingroute r : routes) {
            if (r.getcost() <= maxBudget && r.getdays() <= maxDays) {
                result.add(r);
            }
        }
        return result;
    }

    public ArrayList<shippingroute> getall() {
        return new ArrayList<>(routes);
    }

    public shippingroute get(String id) {
        if (id == null) return null;
        for (shippingroute r : routes) {
            if (r.getid().equalsIgnoreCase(id.trim())) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<shippingroute> getSortedRoutes(boolean byCost) {
        ArrayList<shippingroute> copy = new ArrayList<>(routes);
        if (byCost) {
            Collections.sort(copy, new routecostsorter());
        } else {
            Collections.sort(copy, new routetimesorter());
        }
        return copy;
    }
}
