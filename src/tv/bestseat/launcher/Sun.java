package tv.bestseat.launcher;

import java.util.Calendar;
import java.util.TimeZone;

/** Sunrise and sunset from latitude and longitude (NOAA approximation, good to a few minutes). */
final class Sun {

    private Sun() {
    }

    /** {sunrise, sunset} in epoch millis for the calendar day of nowMs in tz; null in polar day or night. */
    static long[] times(double lat, double lon, long nowMs, TimeZone tz) {
        Calendar local = Calendar.getInstance(tz);
        local.setTimeInMillis(nowMs);
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.clear();
        utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH));
        double g = 2 * Math.PI / 365 * (local.get(Calendar.DAY_OF_YEAR) - 1);
        double eqTime = 229.18 * (0.000075 + 0.001868 * Math.cos(g) - 0.032077 * Math.sin(g)
                - 0.014615 * Math.cos(2 * g) - 0.040849 * Math.sin(2 * g));
        double decl = 0.006918 - 0.399912 * Math.cos(g) + 0.070257 * Math.sin(g)
                - 0.006758 * Math.cos(2 * g) + 0.000907 * Math.sin(2 * g)
                - 0.002697 * Math.cos(3 * g) + 0.00148 * Math.sin(3 * g);
        double latR = Math.toRadians(lat);
        double cosHa = Math.cos(Math.toRadians(90.833)) / (Math.cos(latR) * Math.cos(decl))
                - Math.tan(latR) * Math.tan(decl);
        if (cosHa < -1 || cosHa > 1) return null;
        double ha = Math.toDegrees(Math.acos(cosHa));
        long base = utc.getTimeInMillis();
        long rise = base + Math.round((720 - 4 * (lon + ha) - eqTime) * 60000);
        long set = base + Math.round((720 - 4 * (lon - ha) - eqTime) * 60000);
        return new long[]{rise, set};
    }

    /** Next sunrise or sunset after nowMs, or 0 if there is none (polar day or night). */
    static long nextChange(double lat, double lon, long nowMs, TimeZone tz) {
        for (int day = 0; day < 2; day++) {
            long[] t = times(lat, lon, nowMs + day * 86400000L, tz);
            if (t == null) return 0;
            if (t[0] > nowMs) return t[0];
            if (t[1] > nowMs) return t[1];
        }
        return 0;
    }
}
