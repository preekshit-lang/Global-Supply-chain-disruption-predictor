package model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class shipment extends baseentity {
    public static final String TABLE_NAME = "shipments";

    public static final String ordered = "ordered";
    public static final String in_transit = "in_transit";
    public static final String delayed = "delayed";
    public static final String rerouted = "rerouted";
    public static final String delivered = "delivered";
    public static final String[] statuslist = {ordered, in_transit, delayed, rerouted, delivered};

    private String supplierid;
    private int quantity;
    private String routeid;
    private String status;
    private int expecteddays;
    private int delaydays;
    private String delayreason;

    public shipment(String id, String material, String supplierid, int quantity, String routeid, int expecteddays) {
        super(id, material);
        this.supplierid = supplierid;
        this.quantity = quantity;
        this.routeid = routeid;
        this.status = ordered;
        this.expecteddays = expecteddays;
        this.delaydays = 0;
        this.delayreason = "none";
    }

    public void updatestatus(String newstatus) {
        this.status = newstatus.toLowerCase();
        if (this.status.equals(delivered)) {
            this.delayreason = "completed";
        }
    }

    public void adddelay(int extradays, String reason) {
        this.delaydays += Math.max(0, extradays);
        if (this.delaydays > 0) {
            this.status = delayed;
            this.delayreason = reason;
        }
    }

    public void applyReroute(String newRouteId, int newExpectedDays) {
        this.routeid = newRouteId;
        this.expecteddays = newExpectedDays;
        this.delaydays = 0;
        this.status = rerouted;
        this.delayreason = "rerouted_to_" + newRouteId;
    }

    public String getsupplierid() { return supplierid; }
    public int getquantity() { return quantity; }
    public String getrouteid() { return routeid; }
    public String getstatus() { return status; }
    public int getexpecteddays() { return expecteddays; }
    public int getdelaydays() { return delaydays; }
    public String getdelayreason() { return delayreason; }
    public int gettotaldays() { return expecteddays + delaydays; }

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    // Binds this shipment's fields to a JDBC PreparedStatement
    public void bindToStatement(PreparedStatement ps) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, supplierid);
        ps.setInt(4, quantity);
        ps.setString(5, routeid);
        ps.setInt(6, expecteddays);
        ps.setString(7, status);
        ps.setInt(8, delaydays);
        ps.setString(9, delayreason);
    }

    // Builds a shipment object directly from a JDBC ResultSet row
    public static shipment fromResultSet(ResultSet rs) throws SQLException {
        shipment s = new shipment(
                rs.getString("id"),
                rs.getString("material_name"),
                rs.getString("supplier_id"),
                rs.getInt("quantity"),
                rs.getString("route_id"),
                rs.getInt("expected_days"));
        s.status = rs.getString("status");
        s.delaydays = rs.getInt("delay_days");
        String reason = rs.getString("delay_reason");
        s.delayreason = (reason == null || reason.trim().isEmpty()) ? "none" : reason;
        return s;
    }

    public String toCsvRow() {
        return id + "," + name + "," + supplierid + "," + quantity + "," + routeid + ","
                + expecteddays + "," + status + "," + delaydays + "," + delayreason;
    }

    public static shipment fromCsvRow(String line) {
        String[] p = line.split(",");
        if (p.length < 8) return null;
        shipment s = new shipment(p[0].trim(), p[1].trim(), p[2].trim(),
                Integer.parseInt(p[3].trim()), p[4].trim(), Integer.parseInt(p[5].trim()));
        s.status = p[6].trim();
        s.delaydays = Integer.parseInt(p[7].trim());
        s.delayreason = p.length >= 9 ? p[8].trim() : "none";
        return s;
    }

    @Override
    public String getSummary() {
        return name + " (" + quantity + "u) | " + routeid + " | " + status.toUpperCase()
                + " | " + gettotaldays() + "d (+" + delaydays + "d)";
    }
}
