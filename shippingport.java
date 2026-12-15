package model;

public class shippingport extends baseentity {
    private String country;
    private String status;

    public shippingport(String id, String name, String country, String status) {
        super(id, name);
        this.country = country;
        this.status = status == null ? "open" : status.toLowerCase();
    }

    public boolean isCongested() {
        return status.equalsIgnoreCase("busy") || status.equalsIgnoreCase("congested");
    }

    public int getEstimatedCongestionDelay() {
        if (status.equalsIgnoreCase("closed")) return 5;
        if (isCongested()) return 2;
        return 0;
    }

    public void setStatus(String status) {
        this.status = status.toLowerCase();
    }

    public String getcountry() {
        return country;
    }

    public String getstatus() {
        return status;
    }

    @Override
    public String getSummary() {
        return country + " | status: " + status.toUpperCase()
                + " (congestion buffer: +" + getEstimatedCongestionDelay() + "d)";
    }
}
