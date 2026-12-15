package model;

public class rerouteoption extends baseentity {
    private String shipmentId;
    private String oldRouteId;
    private String newRouteId;
    private int daysSaved;
    private double routeSwitchCost;
    private double avoidedLoss;
    private double netSavings;
    private boolean worthSwitching;

    public rerouteoption(String shipmentId, String oldRouteId, String newRouteId,
                         int daysSaved, double routeSwitchCost, double avoidedLoss) {
        super("rr-" + shipmentId + "-" + newRouteId, "Reroute to " + newRouteId);
        this.shipmentId = shipmentId;
        this.oldRouteId = oldRouteId;
        this.newRouteId = newRouteId;
        this.daysSaved = daysSaved;
        this.routeSwitchCost = routeSwitchCost;
        this.avoidedLoss = avoidedLoss;
        this.netSavings = avoidedLoss - routeSwitchCost;
        this.worthSwitching = daysSaved > 0 && netSavings > 0;
    }

    public String getShipmentId() { return shipmentId; }
    public String getOldRouteId() { return oldRouteId; }
    public String getNewRouteId() { return newRouteId; }
    public int getDaysSaved() { return daysSaved; }
    public double getRouteSwitchCost() { return routeSwitchCost; }
    public double getAvoidedLoss() { return avoidedLoss; }
    public double getNetSavings() { return netSavings; }
    public boolean isWorthSwitching() { return worthSwitching; }

    @Override
    public String getSummary() {
        String verdict = worthSwitching ? "RECOMMENDED" : "NOT_PROFITABLE";
        return oldRouteId + "->" + newRouteId + " | saves " + daysSaved + "d | net: rs. "
                + String.format("%.0f", netSavings) + " [" + verdict + "]";
    }
}
