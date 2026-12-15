package model;

public class rawmaterial extends baseentity {
    private String category;
    private double unitcost;
    private int minimumOrderQty;

    public rawmaterial(String id, String name, String category, double unitcost) {
        this(id, name, category, unitcost, 50);
    }

    public rawmaterial(String id, String name, String category, double unitcost, int minimumOrderQty) {
        super(id, name);
        this.category = category;
        this.unitcost = unitcost;
        this.minimumOrderQty = minimumOrderQty;
    }

    public double calculateBatchCost(int quantity) {
        return unitcost * Math.max(0, quantity);
    }

    public boolean meetsMinimumOrder(int quantity) {
        return quantity >= minimumOrderQty;
    }

    public String getcategory() {
        return category;
    }

    public double getunitcost() {
        return unitcost;
    }

    public int getMinimumOrderQty() {
        return minimumOrderQty;
    }

    @Override
    public String getSummary() {
        return category + " | unit: rs. " + String.format("%.2f", unitcost) + " | min qty: " + minimumOrderQty;
    }
}
