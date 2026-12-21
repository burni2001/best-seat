package tv.bestseat.launcher;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;

import java.util.ArrayList;
import java.util.List;

/**
 * Kurzübersicht aus der App Smarthome TV (nur lesen, Smarthome TV spricht mit den Geräten).
 * Schnittstelle: content://de.oettlin.smarthometv.summary/status, eine Zeile pro Info
 * (key, label, text, icon, alert, updated). Welche Infos erscheinen, wählt der Nutzer in Best Seat.
 */
final class SmarthomeSummary {

    static final String PACKAGE = "de.oettlin.smarthometv";
    static final Uri URI = Uri.parse("content://de.oettlin.smarthometv.summary/status");
    /** Bild-in-Bild des 3D-Druckers: Zustand (Spalten on, mode, available) und Schalter (Broadcast, Extra "on"). */
    static final Uri PIP_URI = Uri.parse("content://de.oettlin.smarthometv.summary/pip");
    static final String TOGGLE_PIP = "de.oettlin.smarthometv.action.TOGGLE_PIP";

    static final class Item {
        final String key, label, text, alert;

        Item(String key, String label, String text, String alert) {
            this.key = key;
            this.label = label;
            this.text = text;
            this.alert = alert;
        }
    }

    private SmarthomeSummary() {
    }

    static boolean installed(Context c) {
        try {
            c.getPackageManager().getPackageInfo(PACKAGE, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Intent, der Smarthome TV öffnet (oder null). */
    static Intent launchIntent(Context c) {
        Intent i = c.getPackageManager().getLeanbackLaunchIntentForPackage(PACKAGE);
        if (i == null) i = c.getPackageManager().getLaunchIntentForPackage(PACKAGE);
        return i == null ? null : i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** Drucker-Bild-in-Bild umschalten; Smarthome TV meldet das Ergebnis selbst mit einer kurzen Einblendung. */
    static void togglePip(Context c) {
        c.sendBroadcast(new Intent(TOGGLE_PIP).setPackage(PACKAGE));
    }

    /** Ist das Drucker-Bild-in-Bild an? null: unbekannt (ältere Smarthome TV). Blockiert: nicht im UI-Thread. */
    static Boolean pipOn(Context c) {
        if (!installed(c)) return null;
        try (Cursor cur = c.getContentResolver().query(PIP_URI, null, null, null, null)) {
            if (cur == null || !cur.moveToFirst()) return null;
            int on = cur.getColumnIndex("on");
            return on < 0 ? null : cur.getInt(on) == 1;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Alle Infos, die Smarthome TV gerade liefert. Blockiert: nicht im UI-Thread aufrufen. */
    static List<Item> query(Context c) {
        List<Item> out = new ArrayList<>();
        if (!installed(c)) return out;
        try (Cursor cur = c.getContentResolver().query(URI, null, null, null, null)) {
            if (cur == null) return out;
            int key = cur.getColumnIndex("key"), label = cur.getColumnIndex("label");
            int text = cur.getColumnIndex("text"), alert = cur.getColumnIndex("alert");
            if (key < 0 || text < 0) return out;
            while (cur.moveToNext()) {
                out.add(new Item(cur.getString(key), label < 0 ? cur.getString(key) : cur.getString(label),
                        cur.getString(text) == null ? "" : cur.getString(text),
                        alert < 0 || cur.getString(alert) == null ? "" : cur.getString(alert)));
            }
        } catch (RuntimeException e) {
            // Provider fehlt oder Smarthome TV ist gerade nicht erreichbar: nichts anzeigen.
        }
        return out;
    }

    /** Störungen der gewählten Infos oder, ohne Störung, die Texte der gewählten Infos. */
    static String pillText(List<Item> items, java.util.Set<String> chosen) {
        StringBuilder alerts = new StringBuilder(), texts = new StringBuilder();
        for (Item i : items) {
            if (!chosen.contains(i.key)) continue;
            if (!i.alert.isEmpty()) {
                if (alerts.length() > 0) alerts.append(" · ");
                alerts.append(i.alert);
            }
            if (!i.text.isEmpty()) {
                if (texts.length() > 0) texts.append("  ·  ");
                texts.append(prefix(i.key)).append(i.text);
            }
        }
        return alerts.length() > 0 ? alerts.toString() : texts.toString();
    }

    static boolean hasAlert(List<Item> items, java.util.Set<String> chosen) {
        for (Item i : items) if (chosen.contains(i.key) && !i.alert.isEmpty()) return true;
        return false;
    }

    /** Werte ohne eindeutige Einheit bekommen ein Stichwort. */
    private static String prefix(String key) {
        switch (key) {
            case "coffee": return "Kaffee ";
            case "humidity": return "Feuchte ";
            case "battery": return "Akku ";
            case "solar": return "Solar ";
            case "home_load": return "Haus ";
            case "feedin": return "Einspeisung ";
            default: return "";
        }
    }

    /** Meldet Änderungen aus Smarthome TV; mit unregister() wieder abmelden. */
    static ContentObserver register(Context c, Handler handler, Runnable onChange) {
        ContentObserver o = new ContentObserver(handler) {
            @Override
            public void onChange(boolean selfChange) {
                onChange.run();
            }
        };
        try {
            c.getContentResolver().registerContentObserver(URI, true, o);
        } catch (RuntimeException ignored) {
        }
        return o;
    }

    static void unregister(Context c, ContentObserver o) {
        try {
            ContentResolver r = c.getContentResolver();
            r.unregisterContentObserver(o);
        } catch (RuntimeException ignored) {
        }
    }
}
