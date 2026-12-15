package model;

public class suppliercontract extends baseentity {
    private String supplierId;
    private int maxAllowedDelayDays;
    private double penaltyRatePercent;

    public suppliercontract(String id, String supplierId, int maxAllowedDelayDays, double penaltyRatePercent) {
        super(id, "SLA-" + supplierId.toUpperCase());
        this.supplierId = supplierId;
        this.maxAllowedDelayDays = Math.max(0, maxAllowedDelayDays);
        this.penaltyRatePercent = Math.max(0.0, penaltyRatePercent);
    }

    public boolean isBreached(int actualDelayDays) {
        return actualDelayDays > maxAllowedDelayDays;
    }

    public int getBillableDelayDays(int actualDelayDays) {
        return Math.max(0, actualDelayDays - maxAllowedDelayDays);
    }

    public double calculateSlaPenalty(double routeCost, int actualDelayDays) {
        int chargeableDays = getBillableDelayDays(actualDelayDays);
        return routeCost * (penaltyRatePercent / 100.0) * chargeableDays;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public int getMaxAllowedDelayDays() {
        return maxAllowedDelayDays;
    }

    public double getPenaltyRatePercent() {
        return penaltyRatePercent;
    }

    @Override
    public String getSummary() {
        return "supplier: " + supplierId + " | grace: " + maxAllowedDelayDays
                + "d | penalty: " + penaltyRatePercent + "%/day";
    }
}
