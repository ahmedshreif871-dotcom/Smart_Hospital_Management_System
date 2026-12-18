package billing.util;
import java.util.Locale;

public final class Helpers {
    private Helpers() { }

    public static boolean validString(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean validAmount(double value) {
        return value >= 0 && Double.isFinite(value);
    }

    public static boolean validPositive(double value) {
        return value > 0 && Double.isFinite(value);
    }

    public static boolean validPercent(double value) {
        return Double.isFinite(value) && value >= 0 && value <= 100;
    }

// bt7wel mn string L int 
    public static Integer parseInt(String text) {
        if (text == null) return null;
        try {
            return Integer.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Double parseAmount(String text) {
        if (text == null) return null;
        String s = text.trim().replace(",", "");
        if (s.isEmpty()) return null;
        try {
            double d = Double.parseDouble(s);
            if (Double.isNaN(d) || Double.isInfinite(d)) return null; //not a number aw infinite
            return d;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String formatMoney(double value) {
        return String.format(Locale.US, "EGP %,.2f", value);
    }

    public static String plainMoney(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }

    public static double roundMoney(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
