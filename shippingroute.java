package model;

public class shippingroute extends baseentity implements Comparable<shippingroute> {
    private String origin;
    private String destination;
    private String mode;
    private int days;
    private double cost;

    public shippingroute(String id, String name, String origin, String destination, int days, double cost) {
        this(id, name, origin, destination, name.toLowerCase().contains("air") ? "air" : "sea", days, cost);
    }

    public shippingroute(String id, String name, String origin, String destination, String mode, int days, double cost) {
        super(id, name);
        this.origin = origin;
        this.destination = destination;
        this.mode = mode.toLowerCase();
        this.days = days;
        this.cost = cost;
    }

    public String getorigin() { return origin; }
    public String getdestination() { return destination; }
    public String getMode() { return mode; }
    public int getdays() { return days; }
    public double getcost() { return cost; }

    @Override
    public int compareTo(shippingroute other) {
        return Integer.compare(this.days, other.days);
    }

    @Override
    public String getSummary() {
        return origin + "->" + destination + " (" + mode.toUpperCase() + ") | "
                + days + "d | rs. " + String.format("%.0f", cost);
    }
}
