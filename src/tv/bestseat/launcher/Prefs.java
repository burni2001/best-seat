package tv.bestseat.launcher;

import android.content.Context;
import android.content.SharedPreferences;

/** Einstellungen der Oberfläche. */
public final class Prefs {

    // Schlüssel in der Datei „settings“ (auch im Layout-Backup enthalten, deshalb nie umbenennen).
    private static final String K_APPEARANCE = "appearance";
    private static final String K_SETUP_DONE = "setup_done";
    private static final String K_GLASS = "liquid_glass";
    private static final String K_GLASS_OPACITY = "glass_opacity";
    private static final String K_BACKGROUND = "background";
    private static final String K_BLUR_ALL = "blur_all";
    private static final String K_CLOCK_OFFSET = "clock_offset";
    private static final String K_COLUMNS = "columns";
    private static final String K_ROW_END = "row_end";
    private static final String K_FAVORITES = "favorites";
    private static final String K_FONT = "font";
    private static final String K_NON_TV_APPS = "non_tv_apps";
    private static final String K_REDUCE_MOTION = "reduce_motion";
    private static final String K_SAVER_CLOCK = "saver_clock";
    private static final String K_SAVER_DELAY = "saver_delay";
    private static final String K_SAVER_IN_APPS = "saver_in_apps";
    private static final String K_SAVER_LOCATION = "saver_location";
    private static final String K_SAVER_SOURCE = "saver_source";
    private static final String K_SAVER_TOPIC = "saver_topic";
    private static final String K_SHINE = "shine";
    private static final String K_SHINE_SHELF = "shine_shelf";
    private static final String K_SHOW_CLOCK = "show_clock";
    private static final String K_SHOW_VPN = "show_vpn";
    private static final String K_TOP_HIDE = "top_hide_s";
    private static final String K_SMART_ON = "smart_on";
    private static final String K_SMART_KEYS = "smart_keys";
    private static final String K_TILE_HIDDEN = "tile_hidden";
    private static final String K_TILE_SETTINGS = "tile_settings";
    private static final String K_CC_ORDER = "cc_order";
    private static final String K_CC_HIDDEN = "cc_hidden";

    static final int[] COLUMN_CHOICES = {5, 6, 7, 8};

    static final int SAVER_AERIALS = 0;
    static final int SAVER_PHOTOS = 1;
    static final int SAVER_CLOCK = 2;
    static final String[] SAVER_NAMES = {"Aerial videos", "Online photos", "Clock"};
    /** Minuten bis zum Schoner, 0 = aus. */
    static final int[] SAVER_DELAYS = {1, 2, 3, 4, 5, 0};

    private Prefs() {}

    /** Datei der Einstellungen; Profile und App Switcher legen ihre Werte mit hinein. */
    public static SharedPreferences settings(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    private static SharedPreferences sp(Context c) {
        return settings(c);
    }

    private static int getInt(Context c, String key, int def) {
        return sp(c).getInt(key, def);
    }

    private static boolean getBool(Context c, String key, boolean def) {
        return sp(c).getBoolean(key, def);
    }

    private static void put(Context c, String key, int value) {
        sp(c).edit().putInt(key, value).apply();
    }

    private static void put(Context c, String key, boolean value) {
        sp(c).edit().putBoolean(key, value).apply();
    }

    static int columns(Context c) {
        return getInt(c, K_COLUMNS, 6);
    }

    static void setColumns(Context c, int value) {
        put(c, K_COLUMNS, value);
    }

    static final int ROW_END_NOTHING = 0;
    static final int ROW_END_WRAP = 1;
    static final String[] ROW_END_NAMES = {"Do nothing", "Next/previous row"};

    /** Right on the last tile of a row / left on the first: stay, or wrap into the next/previous row (default). */
    static int rowEnd(Context c) {
        return getInt(c, K_ROW_END, ROW_END_WRAP) == ROW_END_NOTHING ? ROW_END_NOTHING : ROW_END_WRAP;
    }

    static void setRowEnd(Context c, int value) {
        put(c, K_ROW_END, value);
    }

    static boolean nonTvApps(Context c) {
        return getBool(c, K_NON_TV_APPS, false);
    }

    static void setNonTvApps(Context c, boolean value) {
        put(c, K_NON_TV_APPS, value);
    }

    private static final String K_VPN_APPS = "vpn_prompt_apps";

    /** Apps, vor deren Start bei getrenntem VPN gefragt wird (W127). */
    static java.util.Set<String> vpnApps(Context c) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (String p : sp(c).getString(K_VPN_APPS, "").split(",")) {
            if (!p.isEmpty()) out.add(p);
        }
        return out;
    }

    static void setVpnApp(Context c, String pkg, boolean ask) {
        java.util.Set<String> set = vpnApps(c);
        if (ask) set.add(pkg); else set.remove(pkg);
        sp(c).edit().putString(K_VPN_APPS, String.join(",", set)).apply();
    }

    /** Seconds without a key until the clock and infos at the top fade (0 = never), default 8. */
    static int topHideSeconds(Context c) {
        return Math.max(0, Math.min(30, getInt(c, K_TOP_HIDE, 8)));
    }

    static void setTopHideSeconds(Context c, int s) {
        put(c, K_TOP_HIDE, Math.max(0, Math.min(30, s)));
    }

    /** Smarthome-Anzeige oben (Daten aus Smarthome TV), Standard aus. */
    static boolean showSmart(Context c) {
        return getBool(c, K_SMART_ON, false);
    }

    static void setShowSmart(Context c, boolean value) {
        put(c, K_SMART_ON, value);
    }

    /** Schlüssel der Infos, die in der Smarthome-Pille erscheinen. */
    static java.util.Set<String> smartKeys(Context c) {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        for (String k : sp(c).getString(K_SMART_KEYS, "").split(",")) {
            if (!k.isEmpty()) out.add(k);
        }
        return out;
    }

    static void setSmartKey(Context c, String key, boolean on) {
        java.util.Set<String> set = smartKeys(c);
        if (on) set.add(key); else set.remove(key);
        sp(c).edit().putString(K_SMART_KEYS, String.join(",", set)).apply();
    }

    static boolean showVpn(Context c) {
        return getBool(c, K_SHOW_VPN, true);
    }

    static void setShowVpn(Context c, boolean value) {
        put(c, K_SHOW_VPN, value);
    }

    static int saverSource(Context c) {
        return getInt(c, K_SAVER_SOURCE, SAVER_AERIALS);
    }

    static void setSaverSource(Context c, int value) {
        put(c, K_SAVER_SOURCE, value);
    }

    static int saverTopic(Context c) {
        return getInt(c, K_SAVER_TOPIC, 0);
    }

    static void setSaverTopic(Context c, int value) {
        put(c, K_SAVER_TOPIC, value);
    }

    static int saverDelay(Context c) {
        return getInt(c, K_SAVER_DELAY, 5);
    }

    static void setSaverDelay(Context c, int value) {
        put(c, K_SAVER_DELAY, value);
    }

    /** Schoner auch starten, wenn eine andere App untätig vorne ist (W133). */
    static boolean saverInApps(Context c) {
        return getBool(c, K_SAVER_IN_APPS, true);
    }

    static void setSaverInApps(Context c, boolean value) {
        put(c, K_SAVER_IN_APPS, value);
    }

    static boolean saverClock(Context c) {
        return getBool(c, K_SAVER_CLOCK, true);
    }

    static void setSaverClock(Context c, boolean value) {
        put(c, K_SAVER_CLOCK, value);
    }

    static boolean saverLocation(Context c) {
        return getBool(c, K_SAVER_LOCATION, true);
    }

    static void setSaverLocation(Context c, boolean value) {
        put(c, K_SAVER_LOCATION, value);
    }

    /** Spoke spinner on missing USB tiles; off = whole tile pulses. */
    static boolean usbSpinner(Context c) {
        return getBool(c, "usb_spinner", true);
    }

    static void setUsbSpinner(Context c, boolean value) {
        put(c, "usb_spinner", value);
    }

    /** Lichtstreifen über der fokussierten Kachel/Karte. */
    static boolean shine(Context c) {
        return getBool(c, K_SHINE, true);
    }

    /** Bewegung reduzieren (W83): Ein- und Auszoomen von Apps, Ordnern und Kontrollzentrum nur als Überblendung. */
    static boolean reduceMotion(Context c) {
        return getBool(c, K_REDUCE_MOTION, false);
    }

    static void setReduceMotion(Context c, boolean value) {
        put(c, K_REDUCE_MOTION, value);
    }

    static void setShine(Context c, boolean value) {
        put(c, K_SHINE, value);
    }

    /** Oberste Reihe als Favoriten-Leiste; nur sie füllt den Top Shelf (W14/W17). */
    static boolean favorites(Context c) {
        return getBool(c, K_FAVORITES, true);
    }

    static void setFavorites(Context c, boolean value) {
        put(c, K_FAVORITES, value);
    }

    static final int BG_MATCHING = 0;
    static final int BG_BLURRED = 1;
    static final int BG_CONTENT = 2;
    static final String[] BACKGROUND_NAMES = {"Matching color", "Blurred content", "Content"};

    /** Hintergrund der ganzen Startseite: passende Farbe, unscharfer oder scharfer Inhalt. */
    static int background(Context c) {
        return Math.max(0, Math.min(BACKGROUND_NAMES.length - 1, getInt(c, K_BACKGROUND, BG_BLURRED)));
    }

    static void setBackground(Context c, int value) {
        put(c, K_BACKGROUND, value);
    }

    /** Let the system night mode follow the own Light/Dark (needs adb access). */
    static boolean syncSystemTheme(Context c) {
        return getBool(c, "sync_system_theme", true);
    }

    static void setSyncSystemTheme(Context c, boolean value) {
        put(c, "sync_system_theme", value);
    }

    /** Ein Schalter für alle Weichzeichner-Effekte (Hintergrund, Ordner, Fenster, App Switcher). */
    public static boolean blurEnabled(Context c) {
        return getBool(c, K_BLUR_ALL, true);
    }

    static void setBlurEnabled(Context c, boolean value) {
        put(c, K_BLUR_ALL, value);
    }

    /** Uhrzeit in der Pille der Startseite (aus = nur das Profilbild). */
    static boolean showClock(Context c) {
        return getBool(c, K_SHOW_CLOCK, true);
    }

    static void setShowClock(Context c, boolean value) {
        put(c, K_SHOW_CLOCK, value);
    }

    /** Lichtstreifen über der fokussierten Top-Shelf-Karte (W13). */
    static boolean shineShelf(Context c) {
        return getBool(c, K_SHINE_SHELF, true);
    }

    static void setShineShelf(Context c, boolean value) {
        put(c, K_SHINE_SHELF, value);
    }

    /** Reihenfolge der Kontrollzentrum-Kacheln; fehlende IDs hinten anhängen, unbekannte weglassen. */
    static java.util.List<String> controlOrder(Context c) {
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.List<String> known = java.util.Arrays.asList(ControlItems.IDS);
        for (String id : ccGet(c, K_CC_ORDER).split(",")) {
            if (known.contains(id) && !out.contains(id)) out.add(id);
        }
        for (String id : ControlItems.IDS) {
            if (!out.contains(id)) out.add(id);
        }
        return out;
    }

    static void setControlOrder(Context c, java.util.List<String> order) {
        sp(c).edit().putString(ccKey(c, K_CC_ORDER), String.join(",", order)).apply();
    }

    static java.util.Set<String> controlHidden(Context c) {
        java.util.Set<String> out = new java.util.HashSet<>();
        java.util.Set<String> shown = new java.util.HashSet<>();
        for (String id : ccGet(c, K_CC_HIDDEN).split(",")) {
            if (id.isEmpty()) continue;
            if (id.startsWith("+")) shown.add(id.substring(1));
            else out.add(id);
        }
        // Optional tiles stay hidden until the user has switched them on ("+id" marker).
        for (String id : ControlItems.OFF_BY_DEFAULT) {
            if (!shown.contains(id)) out.add(id);
        }
        return out;
    }

    static void setControlHidden(Context c, java.util.Set<String> hidden) {
        java.util.List<String> parts = new java.util.ArrayList<>(hidden);
        for (String id : ControlItems.OFF_BY_DEFAULT) {
            if (!hidden.contains(id)) parts.add("+" + id);
        }
        sp(c).edit().putString(ccKey(c, K_CC_HIDDEN), String.join(",", parts)).apply();
    }

    /** Kontrollzentrum je Profil (W): p0 behält die alten Schlüssel, andere Profile hängen ihre id an. */
    private static String ccKey(Context c, String base) {
        String id = Profiles.currentId(c);
        return "p0".equals(id) ? base : base + "_" + id;
    }

    /** Wert des Profils; hat es noch keinen eigenen, gilt der des ersten Profils. */
    private static String ccGet(Context c, String base) {
        String own = sp(c).getString(ccKey(c, base), null);
        return own != null ? own : sp(c).getString(base, "");
    }

    static void resetControl(Context c) {
        // Leerer Wert statt Entfernen: sonst übernähme ein weiteres Profil wieder die Kacheln des ersten.
        sp(c).edit().putString(ccKey(c, K_CC_ORDER), "").putString(ccKey(c, K_CC_HIDDEN), "").apply();
    }

    // ---- W22: eingebaute Kacheln am Ende der Startseite

    static boolean settingsTile(Context c) {
        return getBool(c, K_TILE_SETTINGS, true);
    }

    static void setSettingsTile(Context c, boolean value) {
        put(c, K_TILE_SETTINGS, value);
    }

    static boolean hiddenTile(Context c) {
        return getBool(c, K_TILE_HIDDEN, true);
    }

    static void setHiddenTile(Context c, boolean value) {
        put(c, K_TILE_HIDDEN, value);
    }

    // ---- W23: Zeitzone der eigenen Uhren (der TV läuft auf UTC)

    /** Hours the clocks run ahead of TV time (-12..12); default +1 = Germany in winter. */
    static int clockOffset(Context c) {
        return Math.max(-12, Math.min(12, getInt(c, K_CLOCK_OFFSET, 1)));
    }

    static void setClockOffset(Context c, int hours) {
        put(c, K_CLOCK_OFFSET, Math.max(-12, Math.min(12, hours)));
    }

    /** Zone of the own clocks: TV zone shifted by the chosen hours. */
    static java.util.TimeZone clockTimeZone(Context c) {
        int minutes = java.util.TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000
                + clockOffset(c) * 60;
        int abs = Math.abs(minutes);
        return java.util.TimeZone.getTimeZone(String.format(java.util.Locale.US, "GMT%s%02d:%02d",
                minutes < 0 ? "-" : "+", abs / 60, abs % 60));
    }

    /** Uhr auf die gewählte Zeitzone stellen. */
    static void applyZone(Context c, android.widget.TextClock clock) {
        clock.setTimeZone(clockTimeZone(c).getID());
    }

    // ---- Erscheinungsbild: Dunkel, Hell oder Automatisch (tagsüber hell)

    static final String[] APPEARANCE_NAMES = {"Dark", "Light", "Automatic"};

    static int appearance(Context c) {
        int i = getInt(c, K_APPEARANCE, 0);
        return i >= 0 && i < APPEARANCE_NAMES.length ? i : 0;
    }

    static void setAppearance(Context c, int index) {
        put(c, K_APPEARANCE, index);
    }

    /** Light with "Light"; with "Automatic" from sunrise to sunset (7 to 19 h where there is no sun event). */
    static boolean isLight(Context c) {
        int mode = appearance(c);
        if (mode != 2) return mode == 1;
        long now = System.currentTimeMillis();
        if (autoKind(c) == 1) {
            int hour = java.util.Calendar.getInstance(clockTimeZone(c)).get(java.util.Calendar.HOUR_OF_DAY);
            int from = lightFrom(c), to = darkFrom(c);
            return from <= to ? hour >= from && hour < to : hour >= from || hour < to;
        }
        double[] loc = sunLocation(c);
        long[] t = Sun.times(loc[0], loc[1], now, clockTimeZone(c));
        if (t != null) return now >= t[0] && now < t[1];
        int hour = java.util.Calendar.getInstance(clockTimeZone(c)).get(java.util.Calendar.HOUR_OF_DAY);
        return hour >= 7 && hour < 19;
    }

    // ---- Automatic look: by sunrise and sunset (0) or by fixed hours (1)

    static final String[] AUTO_KIND_NAMES = {"Sunrise and sunset", "Time"};

    static int autoKind(Context c) {
        int i = getInt(c, "auto_kind", 0);
        return i == 1 ? 1 : 0;
    }

    static void setAutoKind(Context c, int index) {
        put(c, "auto_kind", index);
    }

    /** Hour (0..23, clock time) from which the light look starts. */
    static int lightFrom(Context c) {
        return Math.max(0, Math.min(23, getInt(c, "light_from", 7)));
    }

    /** Hour (0..23, clock time) from which the dark look starts. */
    static int darkFrom(Context c) {
        return Math.max(0, Math.min(23, getInt(c, "dark_from", 19)));
    }

    static void setLightFrom(Context c, int hour) {
        put(c, "light_from", Math.max(0, Math.min(23, hour)));
    }

    static void setDarkFrom(Context c, int hour) {
        put(c, "dark_from", Math.max(0, Math.min(23, hour)));
    }

    // ---- Location for sunrise and sunset: from the system or typed in

    static final String[] LOCATION_NAMES = {"System", "Manual"};

    static int locationSource(Context c) {
        int i = getInt(c, "location_source", 0);
        return i >= 0 && i < LOCATION_NAMES.length ? i : 0;
    }

    static void setLocationSource(Context c, int index) {
        put(c, "location_source", index);
    }

    /** Typed-in position in hundredths of a degree; default Berlin. */
    static double manualLat(Context c) {
        return getInt(c, "location_lat", 5252) / 100.0;
    }

    static double manualLon(Context c) {
        return getInt(c, "location_lon", 1340) / 100.0;
    }

    static void setManualLocation(Context c, double lat, double lon) {
        put(c, "location_lat", (int) Math.round(lat * 100));
        put(c, "location_lon", (int) Math.round(lon * 100));
    }

    /** {latitude, longitude}: last system position if chosen and known, else the typed-in one. */
    static double[] sunLocation(Context c) {
        if (locationSource(c) == 0
                && c.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try {
                android.location.LocationManager lm = (android.location.LocationManager)
                        c.getSystemService(Context.LOCATION_SERVICE);
                android.location.Location best = null;
                for (String p : lm.getAllProviders()) {
                    android.location.Location l = lm.getLastKnownLocation(p);
                    if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
                }
                if (best != null) return new double[]{best.getLatitude(), best.getLongitude()};
            } catch (Exception ignored) {
            }
        }
        return new double[]{manualLat(c), manualLon(c)};
    }

    /** Epoch millis of the next sunrise or sunset in Automatic mode, or 0. */
    static long nextThemeChange(Context c) {
        if (appearance(c) != 2) return 0;
        if (autoKind(c) == 1) {
            // Next full hour at which the look switches (clock time zone).
            java.util.Calendar cal = java.util.Calendar.getInstance(clockTimeZone(c));
            long best = 0;
            for (int hour : new int[]{lightFrom(c), darkFrom(c)}) {
                java.util.Calendar t = (java.util.Calendar) cal.clone();
                t.set(java.util.Calendar.HOUR_OF_DAY, hour);
                t.set(java.util.Calendar.MINUTE, 0);
                t.set(java.util.Calendar.SECOND, 0);
                t.set(java.util.Calendar.MILLISECOND, 0);
                if (t.getTimeInMillis() <= cal.getTimeInMillis()) t.add(java.util.Calendar.DAY_OF_MONTH, 1);
                if (best == 0 || t.getTimeInMillis() < best) best = t.getTimeInMillis();
            }
            return best;
        }
        double[] loc = sunLocation(c);
        return Sun.nextChange(loc[0], loc[1], System.currentTimeMillis(), clockTimeZone(c));
    }

    // ---- Schrift (W115): Roboto oder eine mitgelieferte freie Schrift (Fonts.NAMES)

    static int font(Context c) {
        int i = getInt(c, K_FONT, 0);
        return i >= 0 && i < Fonts.NAMES.length ? i : 0;
    }

    static void setFont(Context c, int index) {
        put(c, K_FONT, index);
    }

    // ---- W21: Profil im Kontrollzentrum

    // Name und Bild gehören zum aktuellen Profil (W11).
    static String userName(Context c) {
        return Profiles.current(c).name;
    }

    static void setUserName(Context c, String name) {
        Profiles.update(c, Profiles.currentId(c), name, null);
    }

    /** Profilbilder: 0 = Anfangsbuchstabe, sonst Emoji. */
    static final String[] AVATARS = {"", e(0x1F98A), e(0x1F43C), e(0x1F42F), e(0x1F981), e(0x1F438), e(0x1F427),
            e(0x1F419), e(0x1F680), e(0x1F3AE),
            // W26: mehr Tiere (Reihenfolge oben bleibt, damit gewählte Bilder gleich bleiben).
            e(0x1F436), e(0x1F431), e(0x1F430), e(0x1F43B), e(0x1F428), e(0x1F42D), e(0x1F439), e(0x1F994),
            e(0x1F9A6), e(0x1F9A5), e(0x1F412), e(0x1F418), e(0x1F992), e(0x1F993), e(0x1F984), e(0x1F434),
            e(0x1F42E), e(0x1F437), e(0x1F411), e(0x1F414), e(0x1F986), e(0x1F989), e(0x1F99C), e(0x1F42C),
            e(0x1F433), e(0x1F988), e(0x1F422), e(0x1F996), e(0x1F41D), e(0x1F98B)};

    private static String e(int codePoint) {
        return new String(Character.toChars(codePoint));
    }

    /** Einrichtungsassistent schon gezeigt (W124). */
    static boolean setupDone(Context c) {
        return getBool(c, K_SETUP_DONE, false);
    }

    static void setSetupDone(Context c, boolean value) {
        put(c, K_SETUP_DONE, value);
    }

    /** Flächen als Glas mit Glanz und Lichtrand zeichnen. */
    static boolean glass(Context c) {
        return getBool(c, K_GLASS, false);
    }

    static void setGlass(Context c, boolean value) {
        put(c, K_GLASS, value);
    }

    /** Deckkraft aller Glasflächen, 0..100; der Standard entspricht dem bisherigen Aussehen. */
    static int glassOpacity(Context c) {
        return Math.max(0, Math.min(100, getInt(c, K_GLASS_OPACITY, Glass.OPACITY_DEFAULT)));
    }

    static void setGlassOpacity(Context c, int value) {
        put(c, K_GLASS_OPACITY, Math.max(0, Math.min(100, value)));
    }

    // ---- Updates (Settings > General > Updates)
    private static final String K_UPD_INTERVAL = "update_interval";
    private static final String K_UPD_NOTIFY = "update_notify";
    private static final String K_UPD_LAST = "update_last_check";
    private static final String K_UPD_VERSION = "update_version";
    private static final String K_UPD_URL = "update_url";
    private static final String K_UPD_RELEASES = "update_releases";

    /** 0 Never, 1 Daily, 2 Weekly, 3 Monthly. */
    static int updateInterval(Context c) {
        return getInt(c, K_UPD_INTERVAL, 0);
    }

    static void setUpdateInterval(Context c, int value) {
        put(c, K_UPD_INTERVAL, value);
    }

    static boolean updateNotify(Context c) {
        return getBool(c, K_UPD_NOTIFY, true);
    }

    static void setUpdateNotify(Context c, boolean value) {
        put(c, K_UPD_NOTIFY, value);
    }

    static long updateLastCheck(Context c) {
        return sp(c).getLong(K_UPD_LAST, 0L);
    }

    static void setUpdateLastCheck(Context c, long value) {
        sp(c).edit().putLong(K_UPD_LAST, value).apply();
    }

    /** Newest release found by the last check ("" if none). */
    static String updateVersion(Context c) {
        return sp(c).getString(K_UPD_VERSION, "");
    }

    static void setUpdateVersion(Context c, String value) {
        sp(c).edit().putString(K_UPD_VERSION, value).apply();
    }

    static String updateUrl(Context c) {
        return sp(c).getString(K_UPD_URL, "");
    }

    static void setUpdateUrl(Context c, String value) {
        sp(c).edit().putString(K_UPD_URL, value).apply();
    }

    /** JSON list of the latest releases (tag, notes, apk) for the changelog. */
    static String updateReleases(Context c) {
        return sp(c).getString(K_UPD_RELEASES, "[]");
    }

    static void setUpdateReleases(Context c, String value) {
        sp(c).edit().putString(K_UPD_RELEASES, value).apply();
    }
}
