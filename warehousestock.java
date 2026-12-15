package model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class warehousestock extends baseentity {
    public static final String TABLE_NAME = "warehouse_stock";

    private String warehouseid;
    private int availableunits;
    private int reorderThreshold;

    public warehousestock(String id, String materialname, String warehouseid, int availableunits) {
        this(id, materialname, warehouseid, availableunits, 150);
    }

    public warehousestock(String id, String materialname, String warehouseid, int availableunits, int reorderThreshold) {
        super(id, materialname);
        this.warehouseid = warehouseid;
        this.availableunits = Math.max(0, availableunits);
        this.reorderThreshold = Math.max(0, reorderThreshold);
    }

    public int allocateUnits(int requestedUnits) {
        int allocated = Math.min(availableunits, Math.max(0, requestedUnits));
        availableunits -= allocated;
        return allocated;
    }

    public void restockUnits(int addedUnits) {
        if (addedUnits > 0) {
            availableunits += addedUnits;
        }
    }

    public boolean isBelowThreshold() {
        return availableunits < reorderThreshold;
    }

    public String getwarehouseid() {
        return warehouseid;
    }

    public int getavailableunits() {
        return availableunits;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    @Override
    public String getTableName() {
        return TABLE_NAME;
    }

    // Binds this stock record's fields to a JDBC PreparedStatement
    public void bindToStatement(PreparedStatement ps) throws SQLException {
        ps.setString(1, id);
        ps.setString(2, name);
        ps.setString(3, warehouseid);
        ps.setInt(4, availableunits);
        ps.setInt(5, reorderThreshold);
    }

    // Builds a warehousestock object directly from a JDBC ResultSet row
    public static warehousestock fromResultSet(ResultSet rs) throws SQLException {
        return new warehousestock(
                rs.getString("id"),
                rs.getString("material_name"),
                rs.getString("warehouse_id"),
                rs.getInt("available_units"),
                rs.getInt("reorder_threshold"));
    }

    public String toCsvRow() {
        return id + "," + name + "," + warehouseid + "," + availableunits + "," + reorderThreshold;
    }

    public static warehousestock fromCsvRow(String line) {
        String[] p = line.split(",");
        if (p.length < 4) return null;
        int units = Integer.parseInt(p[3].trim());
        int thresh = p.length >= 5 ? Integer.parseInt(p[4].trim()) : 150;
        return new warehousestock(p[0].trim(), p[1].trim(), p[2].trim(), units, thresh);
    }

    @Override
    public String getSummary() {
        String flag = isBelowThreshold() ? " [LOW]" : " [OK]";
        return warehouseid + " | stock: " + availableunits + " units (min: " + reorderThreshold + ")" + flag;
    }
}
