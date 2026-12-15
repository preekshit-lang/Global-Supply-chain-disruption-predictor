package util;

public class impactcalculator {
    private static final double DEFAULT_PENALTY_RATE = 0.05;

    public static double calculateextracost(double routecost, int delaydays) {
        return Math.max(0, routecost) * DEFAULT_PENALTY_RATE * Math.max(0, delaydays);
    }

    public static int calculatelostunits(int dailyoutput, int delaydays) {
        return Math.max(0, dailyoutput) * Math.max(0, delaydays);
    }

    public static double calculateTotalExposure(double slaPenalty, double productionLoss) {
        return Math.max(0, slaPenalty) + Math.max(0, productionLoss);
    }

    public static double calculateNetRerouteSavings(double avoidedLoss, double routeUpgradeCost) {
        return avoidedLoss - routeUpgradeCost;
    }
}
