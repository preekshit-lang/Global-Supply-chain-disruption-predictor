package model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class delayalert extends baseentity {
    public static final String TABLE_NAME = "delay_alerts";

    private String shipmentid;
    private String severity;
    private String message;

    public delayalert(String id, String name, String shipmentid, String message) {
        this(id, name, shipmentid, "HIGH", message);
    }

    public delayalert(String id, String name, String shipmentid, String severity, String message) {
        super(id, name);
        this.shipmentid = shipmentid;
        this.severity = severity;
        this.message = message;
    }

    public String getshipmentid() { return shipmentid; }
    public String getSeverity() { return severity; }
    public String getmessage() { return message; }

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    // Binds this alert's fields to a JDBC PreparedStatement
    public void bindToStatement(PreparedStatement ps) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, shipmentid);
        ps.setString(4, severity);
        ps.setString(5, message);
    }

    // Builds a delayalert object directly from a JDBC ResultSet row
    public static delayalert fromResultSet(ResultSet rs) throws SQLException {
        return new delayalert(
                rs.getString("id"),
                rs.getString("event_name"),
                rs.getString("shipment_id"),
                rs.getString("severity"),
                rs.getString("message"));
    }

    @Override
    public String getSummary() {
        return "[" + severity + "] " + shipmentid + " -> " + message;
    }
}
