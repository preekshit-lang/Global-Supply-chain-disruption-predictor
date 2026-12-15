package model;

public class freighttariff extends baseentity {
    private String mode;
    private double fuelSurchargePercent;
    private double expressMultiplier;

    public freighttariff(String id, String mode, double fuelSurchargePercent, double expressMultiplier) {
        super(id, "Tariff-" + mode.toUpperCase());
        this.mode = mode.toLowerCase();
        this.fuelSurchargePercent = fuelSurchargePercent;
        this.expressMultiplier = expressMultiplier;
    }

    public double computeAdjustedCost(double baseCost, boolean urgentExpress) {
        double withFuel = baseCost * (1.0 + (fuelSurchargePercent / 100.0));
        return urgentExpress ? withFuel * expressMultiplier : withFuel;
    }

    public String getMode() { return mode; }
    public double getFuelSurchargePercent() { return fuelSurchargePercent; }
    public double getExpressMultiplier() { return expressMultiplier; }

    @Override
    public String getSummary() {
        return mode.toUpperCase() + " | fuel: +" + fuelSurchargePercent + "% | express: " + expressMultiplier + "x";
    }
}
