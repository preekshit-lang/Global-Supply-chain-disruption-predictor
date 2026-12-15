package model;

public class customerorder extends baseentity {
    private String productid;
    private int units;
    private int duedays;
    private String fulfillmentStatus;

    public customerorder(String id, String name, String productid, int units, int duedays) {
        super(id, name);
        this.productid = productid;
        this.units = units;
        this.duedays = duedays;
        this.fulfillmentStatus = "ON_TRACK";
    }

    public void setFulfillmentStatus(String fulfillmentStatus) {
        this.fulfillmentStatus = fulfillmentStatus;
    }

    public String getproductid() { return productid; }
    public int getunits() { return units; }
    public int getduedays() { return duedays; }
    public String getFulfillmentStatus() { return fulfillmentStatus; }

    @Override
    public String getSummary() {
        return "prod: " + productid + " | qty: " + units + " | due: " + duedays + "d | " + fulfillmentStatus;
    }
}
