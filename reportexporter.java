package util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.delayalert;
import model.delaycostrecord;
import model.mitigationaction;
import model.shipment;
import service.shipmentanalytics;

public class reportexporter {
    private static final String REPORT_PATH = "data/supply_chain_report.txt";

    public static String exportExecutiveReport(List<shipment> shipments,
                                               List<delayalert> alerts,
                                               List<delaycostrecord> costs,
                                               List<mitigationaction> actions) throws supplychainexception {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();

        shipmentanalytics analytics = new shipmentanalytics();
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (BufferedWriter w = new BufferedWriter(new FileWriter(REPORT_PATH))) {
            w.write("======================================================================");
            w.newLine();
            w.write("  GLOBAL SUPPLY CHAIN DISRUPTION PREDICTOR - EXECUTIVE REPORT (v2.0)");
            w.newLine();
            w.write("  Generated: " + ts);
            w.newLine();
            w.write("======================================================================");
            w.newLine();
            w.newLine();

            w.write("1. STREAM KPI SUMMARY");
            w.newLine();
            w.write("   - Total Shipments       : " + analytics.countTotalShipments(shipments));
            w.newLine();
            w.write("   - Delayed Shipments     : " + analytics.countDelayedShipments(shipments));
            w.newLine();
            w.write("   - Delayed Cargo Units   : " + analytics.getTotalDelayedUnits(shipments));
            w.newLine();
            w.write("   - Average Delay (Days)  : " + String.format("%.1f", analytics.getAverageDelayDays(shipments)));
            w.newLine();
            w.write("   - On-Time Delivery Rate : " + String.format("%.1f%%", analytics.getOnTimeDeliveryRate(shipments)));
            w.newLine();
            w.newLine();

            w.write("2. ACTIVE SHIPMENT REGISTER");
            w.newLine();
            for (shipment s : shipments) {
                w.write("   * " + s.toString());
                w.newLine();
            }
            w.newLine();

            w.write("3. SLA PENALTIES & FINANCIAL EXPOSURE (" + costs.size() + " records)");
            w.newLine();
            for (delaycostrecord c : costs) {
                w.write("   * " + c.toString());
                w.newLine();
            }
            w.newLine();

            w.write("4. TRIGGERED ALERTS & MITIGATION ACTIONS");
            w.newLine();
            for (delayalert a : alerts) {
                w.write("   * " + a.toString());
                w.newLine();
            }
            for (mitigationaction m : actions) {
                w.write("   * " + m.toString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new supplychainexception("FILE_IO_ERROR", "Unable to export report: " + e.getMessage());
        }

        auditlogger.log("REPORT", "Exported executive report to " + REPORT_PATH);
        return REPORT_PATH;
    }
}
