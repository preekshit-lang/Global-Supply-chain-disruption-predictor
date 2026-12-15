package model;

public class delaycostrecord extends baseentity {
    private String shipmentid;
    private double basecost;
    private double extracost;
    private double productionLossCost;

    public delaycostrecord(String id, String name, String shipmentid, double basecost, double extracost) {
        this(id, name, shipmentid, basecost, extracost, 0.0);
    }

    public delaycostrecord(String id, String name, String shipmentid, double basecost, double extracost, double productionLossCost) {
        super(id, name);
        this.shipmentid = shipmentid;
        this.basecost = basecost;
        this.extracost = extracost;
        this.productionLossCost = productionLossCost;
    }

    public String getshipmentid() { return shipmentid; }
    public double getbasecost() { return basecost; }
    public double getextracost() { return extracost; }
    public double getProductionLossCost() { return productionLossCost; }
    public double getTotalExposure() { return extracost + productionLossCost; }

    @Override
    public String getSummary() {
        return shipmentid + " | base: rs. " + String.format("%.0f", basecost)
                + " | sla_pen: rs. " + String.format("%.0f", extracost)
                + " | prod_loss: rs. " + String.format("%.0f", productionLossCost);
    }
}
