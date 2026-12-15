package util;

public class riskscorer {

    public static int calculateRiskScore(int delayDays, boolean portCongested, int bufferUnits, int shipmentQty) {
        int score = delayDays * 14;
        if (portCongested) {
            score += 18;
        }
        if (shipmentQty > 0 && bufferUnits < shipmentQty) {
            score += 22;
        }
        return Math.max(5, Math.min(100, score));
    }

    public static String classifyRisk(int score) {
        if (score >= 70) return "CRITICAL";
        if (score >= 35) return "MEDIUM";
        return "LOW";
    }
}
