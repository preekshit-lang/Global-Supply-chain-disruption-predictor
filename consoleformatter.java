package util;

public class consoleformatter {
    private static final int CONTENT_WIDTH = 66;

    public static String pad(String text, int size) {
        String out = text == null ? "" : text;
        if (out.length() > size) {
            out = out.substring(0, Math.max(0, size - 3)) + "...";
        }
        return String.format("%-" + size + "s", out);
    }

    public static void line() {
        System.out.println("  +" + "-".repeat(CONTENT_WIDTH + 2) + "+");
    }

    public static void doubleline() {
        System.out.println("  +" + "=".repeat(CONTENT_WIDTH + 2) + "+");
    }

    public static void header(String heading) {
        System.out.println();
        doubleline();
        System.out.println("  | " + pad(heading, CONTENT_WIDTH) + " |");
        doubleline();
    }

    public static void title(String text) {
        System.out.println();
        line();
        System.out.println("  | " + pad(text, CONTENT_WIDTH) + " |");
        line();
    }

    public static void row(String text) {
        System.out.println("  | " + pad(text, CONTENT_WIDTH) + " |");
    }

    public static void prompt(String text) {
        System.out.print("  -> " + text);
    }

    public static void success(String msg) {
        row("[OK]   " + msg);
    }

    public static void error(String msg) {
        row("[ERR]  " + msg);
    }

    public static void warn(String msg) {
        row("[WARN] " + msg);
    }
}
