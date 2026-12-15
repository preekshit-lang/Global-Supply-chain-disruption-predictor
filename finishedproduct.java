package model;

public class finishedproduct extends baseentity {
    private String requiredmaterial;
    private int dailyoutput;
    private double unitRevenue;

    public finishedproduct(String id, String name, String requiredmaterial, int dailyoutput) {
        this(id, name, requiredmaterial, dailyoutput, 2500.0);
    }

    public finishedproduct(String id, String name, String requiredmaterial, int dailyoutput, double unitRevenue) {
        super(id, name);
        this.requiredmaterial = requiredmaterial;
        this.dailyoutput = dailyoutput;
        this.unitRevenue = unitRevenue;
    }

    public double calculateDailyRevenueImpact() {
        return dailyoutput * unitRevenue;
    }

    public String getrequiredmaterial() { return requiredmaterial; }
    public int getdailyoutput() { return dailyoutput; }
    public double getUnitRevenue() { return unitRevenue; }

    @Override
    public String getSummary() {
        return "uses: " + requiredmaterial + " | output: " + dailyoutput + "/day | val: rs. " + unitRevenue;
    }
}
