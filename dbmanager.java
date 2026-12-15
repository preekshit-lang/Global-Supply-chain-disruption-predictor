package util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.delayalert;
import model.shipment;
import model.warehousestock;

public class dbmanager {
    // Database connection settings (supports SQLite or MySQL via JDBC)
    private static final String SQLITE_DRIVER = "org.sqlite.JDBC";
    private static final String SQLITE_URL = "jdbc:sqlite:data/supply_chain.db";

    private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/supply_chain_db?useSSL=false&serverTimezone=UTC";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASSWORD = "";

    private static boolean checkedDriver = false;
    private static boolean jdbcReady = false;
    private static String activeDbType = "NONE";

    // Opens a JDBC connection using SQLite first, or MySQL if configured
    public static Connection connect() throws SQLException {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            Class.forName(SQLITE_DRIVER);
            activeDbType = "SQLite";
            return DriverManager.getConnection(SQLITE_URL);
        } catch (ClassNotFoundException ignored) {
            // Try MySQL driver next
        }

        try {
            Class.forName(MYSQL_DRIVER);
            activeDbType = "MySQL";
            return DriverManager.getConnection(MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No JDBC driver JAR found on classpath (SQLite or MySQL).");
        }
    }

    // Checks if JDBC driver & database connection are ready
    public static synchronized boolean isJdbcAvailable() {
        if (checkedDriver) {
            return jdbcReady;
        }
        checkedDriver = true;
        try (Connection conn = connect()) {
            jdbcReady = (conn != null && !conn.isClosed());
            if (jdbcReady) {
                auditlogger.log("JDBC", "Connected to " + activeDbType + " database via JDBC.");
            }
        } catch (SQLException e) {
            jdbcReady = false;
            auditlogger.log("JDBC", "JDBC driver/DB not attached (" + e.getMessage() + "). Using CSV storage.");
        }
        return jdbcReady;
    }

    // Creates SQL tables if they do not exist yet
    public static void initTables() {
        if (!isJdbcAvailable()) {
            return;
        }

        String createShipmentsSql = "CREATE TABLE IF NOT EXISTS " + shipment.TABLE_NAME + " ("
                + "id VARCHAR(50) PRIMARY KEY, "
                + "material_name VARCHAR(100), "
                + "supplier_id VARCHAR(50), "
                + "quantity INT, "
                + "route_id VARCHAR(50), "
                + "expected_days INT, "
                + "status VARCHAR(30), "
                + "delay_days INT, "
                + "delay_reason VARCHAR(150))";

        String createStockSql = "CREATE TABLE IF NOT EXISTS " + warehousestock.TABLE_NAME + " ("
                + "id VARCHAR(50) PRIMARY KEY, "
                + "material_name VARCHAR(100), "
                + "warehouse_id VARCHAR(50), "
                + "available_units INT, "
                + "reorder_threshold INT)";

        String createAlertsSql = "CREATE TABLE IF NOT EXISTS " + delayalert.TABLE_NAME + " ("
                + "id VARCHAR(50) PRIMARY KEY, "
                + "event_name VARCHAR(100), "
                + "shipment_id VARCHAR(50), "
                + "severity VARCHAR(30), "
                + "message VARCHAR(255))";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createShipmentsSql);
            stmt.execute(createStockSql);
            stmt.execute(createAlertsSql);
        } catch (SQLException e) {
            consoleformatter.error("JDBC table setup failed: " + e.getMessage());
        }
    }

    // Saves all shipments into SQL using Member 2's bindToStatement()
    public static boolean saveShipmentsToDb(List<shipment> shipments) {
        if (!isJdbcAvailable()) {
            return false;
        }
        initTables();

        String deleteSql = "DELETE FROM " + shipment.TABLE_NAME;
        String insertSql = "INSERT INTO " + shipment.TABLE_NAME
                + " (id, material_name, supplier_id, quantity, route_id, expected_days, status, delay_days, delay_reason) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             Statement clearStmt = conn.createStatement();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {
            clearStmt.executeUpdate(deleteSql);
            for (shipment s : shipments) {
                s.bindToStatement(ps);
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            consoleformatter.error("JDBC saveShipments failed: " + e.getMessage());
            return false;
        }
    }

    // Loads all shipments from SQL using Member 2's shipment.fromResultSet()
    public static ArrayList<shipment> loadShipmentsFromDb() {
        ArrayList<shipment> list = new ArrayList<>();
        if (!isJdbcAvailable()) {
            return list;
        }
        initTables();

        String query = "SELECT id, material_name, supplier_id, quantity, route_id, "
                + "expected_days, status, delay_days, delay_reason FROM " + shipment.TABLE_NAME;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(shipment.fromResultSet(rs));
            }
        } catch (SQLException e) {
            consoleformatter.error("JDBC loadShipments failed: " + e.getMessage());
        }
        return list;
    }

    // Saves warehouse stock records into SQL using Member 2's bindToStatement()
    public static boolean saveStockToDb(List<warehousestock> stocks) {
        if (!isJdbcAvailable()) {
            return false;
        }
        initTables();

        String deleteSql = "DELETE FROM " + warehousestock.TABLE_NAME;
        String insertSql = "INSERT INTO " + warehousestock.TABLE_NAME
                + " (id, material_name, warehouse_id, available_units, reorder_threshold) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             Statement clearStmt = conn.createStatement();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {
            clearStmt.executeUpdate(deleteSql);
            for (warehousestock ws : stocks) {
                ws.bindToStatement(ps);
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            consoleformatter.error("JDBC saveStock failed: " + e.getMessage());
            return false;
        }
    }

    // Loads warehouse stock records from SQL using Member 2's warehousestock.fromResultSet()
    public static ArrayList<warehousestock> loadStockFromDb() {
        ArrayList<warehousestock> list = new ArrayList<>();
        if (!isJdbcAvailable()) {
            return list;
        }
        initTables();

        String query = "SELECT id, material_name, warehouse_id, available_units, reorder_threshold FROM "
                + warehousestock.TABLE_NAME;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(warehousestock.fromResultSet(rs));
            }
        } catch (SQLException e) {
            consoleformatter.error("JDBC loadStock failed: " + e.getMessage());
        }
        return list;
    }

    // Saves delay alerts into SQL using Member 2's bindToStatement()
    public static boolean saveAlertsToDb(List<delayalert> alerts) {
        if (!isJdbcAvailable()) {
            return false;
        }
        initTables();

        String deleteSql = "DELETE FROM " + delayalert.TABLE_NAME;
        String insertSql = "INSERT INTO " + delayalert.TABLE_NAME
                + " (id, event_name, shipment_id, severity, message) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connect();
             Statement clearStmt = conn.createStatement();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {
            clearStmt.executeUpdate(deleteSql);
            for (delayalert a : alerts) {
                a.bindToStatement(ps);
                ps.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            consoleformatter.error("JDBC saveAlerts failed: " + e.getMessage());
            return false;
        }
    }

    // Loads delay alerts from SQL using Member 2's delayalert.fromResultSet()
    public static ArrayList<delayalert> loadAlertsFromDb() {
        ArrayList<delayalert> list = new ArrayList<>();
        if (!isJdbcAvailable()) {
            return list;
        }
        initTables();

        String query = "SELECT id, event_name, shipment_id, severity, message FROM " + delayalert.TABLE_NAME;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                list.add(delayalert.fromResultSet(rs));
            }
        } catch (SQLException e) {
            consoleformatter.error("JDBC loadAlerts failed: " + e.getMessage());
        }
        return list;
    }
}
