package tv.bestseat.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Einstellungen der Startseite. Hinweiszeile unten zur Zeile mit Fokus. */
public final class SettingsActivity extends Activity {
    /** Schrift beim Aufbau; ändert sie sich, wird die Seite neu erstellt. */
    private int builtFont;


    private LinearLayout list;
    private TextView hint;
    private TextView title;
    private android.widget.ImageView pageIcon;
    /** Zeile, die nach dem Neuaufbau (Wechsel Hell/Dunkel) den Fokus bekommt. */
    private static String focusAfterRecreate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.apply(this);
        builtFont = Prefs.font(this);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Ui.BACKGROUND);
        // Aufbau wie die tvOS-Einstellungen (Screenshots des Nutzers): Titel mittig oben, links großes
        // Symbol der Seite mit Erklärtext darunter, rechts die Liste. Maße in px am TV / 2.
        title = Ui.text(this, "Settings", 26, Ui.TEXT_DIM, true);
        title.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        tp.topMargin = Ui.dp(this, 28);
        root.addView(title, tp);

        pageIcon = new android.widget.ImageView(this);
        pageIcon.setBackground(Ui.rounded(Ui.light ? android.graphics.Color.argb(215, 255, 255, 255)
                : android.graphics.Color.argb(80, 255, 255, 255), Ui.dp(this, 60)));
        int ip = Ui.dp(this, 72);
        pageIcon.setPadding(ip, ip, ip, ip);
        FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(Ui.dp(this, 269), Ui.dp(this, 269));
        ilp.leftMargin = Ui.dp(this, 128);
        ilp.topMargin = Ui.dp(this, 119);
        root.addView(pageIcon, ilp);

        hint = Ui.text(this, "", 13, Ui.TEXT_DIM, false);
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        hint.setMaxLines(4);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(Ui.dp(this, 400),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.leftMargin = Ui.dp(this, 128 + 135 - 200);
        hlp.topMargin = Ui.dp(this, 119 + 269 + 22);
        root.addView(hint, hlp);

        scroll = new ScrollView(this);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(Ui.dp(this, 24));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        list.setClipToPadding(false);
        int pad = Ui.dp(this, 8);
        list.setPadding(pad, pad, pad, Ui.dp(this, 40));
        scroll.addView(list);
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(Ui.dp(this, 406),
                ViewGroup.LayoutParams.MATCH_PARENT);
        slp.leftMargin = Ui.dp(this, 522);
        slp.topMargin = Ui.dp(this, 86);
        root.addView(scroll, slp);
        setContentView(root);
        String firstPage = getIntent().getStringExtra(EXTRA_PAGE);
        if (PAGE_UPDATES.equals(firstPage)) page = PAGE_UPDATES;
        if (pageAfterRecreate != null) {
            page = pageAfterRecreate;
            pageAfterRecreate = null;
        }
        build();
        if (focusAfterRecreate != null) {
            focusTag(focusAfterRecreate);
            focusAfterRecreate = null;
        }
    }

    // Seiten: Übersicht und Untergruppen (W18). Zurück führt von einer Untergruppe zur Übersicht.
    private static final String PAGE_HOME = "home";
    private static final String PAGE_SHELF = "shelf";
    private static final String PAGE_SAVER = "saver";
    private static final String PAGE_CONTROL = "control";
    private static final String PAGE_SWITCHER = "switcher";
    private static final String PAGE_SWITCHER_HIDDEN = "switcher_hidden";
    private static final String PAGE_BACKUP = "backup";
    private static final String PAGE_VPN = "vpn";
    private static final String PAGE_VPN_APPS = "vpn_apps";
    private static final String PAGE_SMART = "smarthome";
    private static final String PAGE_PERMISSIONS = "permissions";
    private static final String PAGE_UPDATES = "updates";
    private static final String PAGE_CHANGELOG = "changelog";
    /** Optional Intent extra: open this page first (the update icon in the pill opens "updates"). */
    static final String EXTRA_PAGE = "page";
    /** Auswahl einer Option als eigene Unterseite mit Haken (wie tvOS „Erscheinungsbild“). */
    private static final String PAGE_CHOICE = "choice";
    private static final String PAGE_APPEARANCE = "appearance";
    /** Page to reopen after recreate() (theme change on a sub page). */
    private static String pageAfterRecreate;
    private String choiceTitle;
    private String[] choiceNames;
    private java.util.function.IntSupplier choiceGet;
    private java.util.function.IntConsumer choiceSet;
    private String choiceHint;
    private String choiceParent;
    private String choiceTag;
    private String choiceIcon;
    private String page;
    private ScrollView scroll;
    /** Kontrollzentrum-Kachel, die gerade verschoben wird (W12). */
    private String movingId;

    private void build() {
        list.removeAllViews();
        if (PAGE_HOME.equals(page)) {
            title.setText("Home Screen");
            homeRows();
        } else if (PAGE_SHELF.equals(page)) {
            title.setText("Content Shelf");
            shelfRows();
        } else if (PAGE_SAVER.equals(page)) {
            title.setText("Screensaver");
            saverRows();
        } else if (PAGE_SWITCHER.equals(page)) {
            title.setText("App Switcher");
            switcherRows();
        } else if (PAGE_SWITCHER_HIDDEN.equals(page)) {
            title.setText("Hidden in App Switcher");
            switcherHiddenRows();
        } else if (PAGE_CONTROL.equals(page)) {
            title.setText("Control Center");
            controlRows();
        } else if (PAGE_VPN.equals(page)) {
            title.setText("VPN");
            vpnRows();
        } else if (PAGE_VPN_APPS.equals(page)) {
            title.setText("Ask for VPN");
            vpnAppsRows();
        } else if (PAGE_SMART.equals(page)) {
            title.setText("Smarthome");
            smartRows();
        } else if (PAGE_PERMISSIONS.equals(page)) {
            title.setText("Permissions");
            permissionRows();
        } else if (PAGE_UPDATES.equals(page)) {
            title.setText("Updates");
            updateRows();
        } else if (PAGE_CHANGELOG.equals(page)) {
            title.setText("Changelog");
            changelogRows();
        } else if (PAGE_BACKUP.equals(page)) {
            title.setText("Backup");
            backupRows();
        } else if (PAGE_APPEARANCE.equals(page)) {
            title.setText("Appearance");
            appearanceRows();
        } else if (PAGE_CHOICE.equals(page)) {
            title.setText(choiceTitle);
            choiceRows();
        } else {
            title.setText("Settings");
            mainRows();
        }
        String icon;
        if (PAGE_HOME.equals(page)) icon = ControlItems.ALL_APPS;
        else if (PAGE_SHELF.equals(page)) icon = ControlItems.PICTURE;
        else if (PAGE_SAVER.equals(page)) icon = ControlItems.SCREENSAVER;
        else if (PAGE_CONTROL.equals(page)) icon = ControlItems.SETTINGS;
        else if (PAGE_SWITCHER.equals(page) || PAGE_SWITCHER_HIDDEN.equals(page)) icon = ControlItems.APP_SWITCHER;
        else if (PAGE_BACKUP.equals(page)) icon = ControlItems.RESTART;
        else if (PAGE_PERMISSIONS.equals(page) || PAGE_SMART.equals(page)) icon = ControlItems.VPN;
        else if (PAGE_UPDATES.equals(page) || PAGE_CHANGELOG.equals(page)) icon = "update";
        else if (PAGE_VPN.equals(page) || PAGE_VPN_APPS.equals(page)) icon = ControlItems.VPN;
        else if (PAGE_CHOICE.equals(page)) icon = choiceIcon;
        else icon = ControlItems.HOME;
        pageIcon.setImageDrawable(new ControlIcons.Icon(icon, Ui.light ? android.graphics.Color.argb(255, 70, 70, 74)
                : android.graphics.Color.argb(255, 40, 40, 42)));
        // Erste wählbare Zeile (Abschnittstitel sind nicht wählbar).
        for (int i = 0; i < list.getChildCount(); i++) {
            if (list.getChildAt(i).isFocusable()) {
                list.getChildAt(i).requestFocus();
                break;
            }
        }
    }

    /** Abschnittstitel in Großbuchstaben wie tvOS (z. B. „ANZEIGEZOOM“). */
    private void section(String text) {
        TextView t = Ui.text(this, text.toUpperCase(java.util.Locale.ROOT), 13, Ui.TEXT_DIM, true);
        t.setPadding(Ui.dp(this, 14), Ui.dp(this, list.getChildCount() == 0 ? 0 : 12), 0, Ui.dp(this, 6));
        list.addView(t);
    }

    /** Zeile mit aktuellem Wert und „›“; OK öffnet die Auswahl als Unterseite. */
    private LinearLayout choiceRow(String label, String[] names, java.util.function.IntSupplier get,
            java.util.function.IntConsumer set, String hintText, String tag) {
        int cur = Math.max(0, Math.min(names.length - 1, get.getAsInt()));
        TextView value = Ui.dimText(this, names[cur] + "  \u203A");
        LinearLayout r = row(label, value, hintText);
        r.setTag(tag);
        String parent = page;
        r.setOnClickListener(v -> {
            choiceTitle = label;
            choiceNames = names;
            choiceGet = get;
            choiceSet = set;
            choiceHint = hintText;
            choiceParent = parent;
            choiceTag = tag;
            choiceIcon = parent == null ? ControlItems.HOME : PAGE_HOME.equals(parent) ? ControlItems.ALL_APPS
                    : PAGE_SAVER.equals(parent) ? ControlItems.SCREENSAVER
                    : PAGE_SWITCHER.equals(parent) ? ControlItems.APP_SWITCHER : ControlItems.HOME;
            page = PAGE_CHOICE;
            build();
            int c = Math.max(0, Math.min(names.length - 1, get.getAsInt()));
            if (c < list.getChildCount()) list.getChildAt(c).requestFocus();
        });
        return r;
    }

    private void choiceRows() {
        int cur = choiceGet.getAsInt();
        for (int i = 0; i < choiceNames.length; i++) {
            final int index = i;
            TextView check = Ui.dimText(this, i == cur ? "\u2713" : "");
            LinearLayout r = row(choiceNames[i], check, choiceHint);
            r.setOnClickListener(v -> {
                choiceSet.accept(index);
                closeChoice();
            });
            // Schriftauswahl: jeden Namen in seiner eigenen Schrift zeigen.
            if ("font".equals(choiceTag) && r.getChildAt(0) instanceof TextView) {
                ((TextView) r.getChildAt(0)).setTypeface(Fonts.get(this, i, Fonts.MEDIUM));
            }
        }
    }

    /** Zurück zur Seite mit der Zeile, deren Wert gewählt wurde. */
    private void closeChoice() {
        if (!PAGE_CHOICE.equals(page)) return;
        page = choiceParent;
        if (Prefs.isLight(this) != Ui.light || Prefs.font(this) != builtFont) {
            // Design oder Schrift gewechselt: Seite neu erstellen, Fokus wieder auf die Zeile.
            focusAfterRecreate = choiceTag;
            pageAfterRecreate = page;
            recreate();
            return;
        }
        build();
        focusTag(choiceTag);
    }

    /** Appearance page: look, the Automatic block with its settings, and the system theme. */
    private void appearanceRows() {
        section("Look");
        lookRow("Dark", 0, "look_dark", "Use the dark look.");
        lookRow("Light", 1, "look_light", "Use the light look.");
        section("Automatic");
        lookRow("Automatic", 2, "look_auto", "Switch between light and dark by itself.");
        if (Prefs.appearance(this) == 2) {
            choiceRow("Based on", Prefs.AUTO_KIND_NAMES, () -> Prefs.autoKind(this),
                    i -> Prefs.setAutoKind(this, i), "Choose when Automatic switches.", "auto_kind");
            if (Prefs.autoKind(this) == 1) {
                lightFromSlider = hourRow("Light from", Prefs.lightFrom(this), "hour_light",
                        "Press left or right to set when the light look starts.");
                darkFromSlider = hourRow("Dark from", Prefs.darkFrom(this), "hour_dark",
                        "Press left or right to set when the dark look starts.");
            } else {
                choiceRow("Location", Prefs.LOCATION_NAMES, () -> Prefs.locationSource(this),
                        i -> {
                            Prefs.setLocationSource(this, i);
                            if (i == 0) grantLocation();
                        }, "Choose where sunrise and sunset are taken from.", "location");
                if (Prefs.locationSource(this) == 1) {
                    TextView coords = Ui.dimText(this, String.format(java.util.Locale.US, "%.2f, %.2f  \u203A",
                            Prefs.manualLat(this), Prefs.manualLon(this)));
                    LinearLayout cr = row("Coordinates", coords, "Enter latitude and longitude for sunrise and sunset.");
                    cr.setTag("coordinates");
                    cr.setOnClickListener(v -> askCoordinates());
                }
            }
        }
        section("System");
        Switch syncTheme = Ui.toggle(this);
        syncTheme.setChecked(Prefs.syncSystemTheme(this));
        row("Sync system theme", syncTheme, "Switch the whole TV to light or dark with Best Seat.")
                .setOnClickListener(v -> {
                    Prefs.setSyncSystemTheme(this, !Prefs.syncSystemTheme(this));
                    syncTheme.setChecked(Prefs.syncSystemTheme(this));
                    SystemTheme.sync(this);
                });
    }

    /** One of Dark, Light, Automatic with a check mark. */
    private void lookRow(String label, int mode, String tag, String hintText) {
        LinearLayout r = row(label, Ui.dimText(this, Prefs.appearance(this) == mode ? "\u2713" : ""), hintText);
        r.setTag(tag);
        r.setOnClickListener(v -> {
            Prefs.setAppearance(this, mode);
            reopenAppearance(tag);
        });
    }

    /** Rebuild the Appearance page; a changed look needs a fresh activity (colours are read at creation). */
    private void reopenAppearance(String tag) {
        if (Prefs.isLight(this) != Ui.light) {
            focusAfterRecreate = tag;
            pageAfterRecreate = PAGE_APPEARANCE;
            recreate();
            return;
        }
        build();
        focusTag(tag);
    }

    private Slider hourRow(String label, int hour, String tag, String hintText) {
        Slider slider = new Slider(this, hour, 0, 23, false);
        LinearLayout r = row(label, slider, hintText);
        r.setTag(tag);
        android.view.View.OnFocusChangeListener f = r.getOnFocusChangeListener();
        r.setOnFocusChangeListener((v, has) -> {
            f.onFocusChange(v, has);
            slider.setFocusedLook(has);
        });
        return slider;
    }

    private void askCoordinates() {
        Dialogs.askText(this, "Latitude, longitude",
                String.format(java.util.Locale.US, "%.2f, %.2f", Prefs.manualLat(this), Prefs.manualLon(this)),
                text -> {
                    String[] p = text.replace(',', ' ').trim().split("\\s+");
                    try {
                        if (p.length != 2) throw new NumberFormatException();
                        double lat = Double.parseDouble(p[0]);
                        double lon = Double.parseDouble(p[1]);
                        if (Math.abs(lat) > 90 || Math.abs(lon) > 180) throw new NumberFormatException();
                        Prefs.setManualLocation(this, lat, lon);
                        reopenAppearance("coordinates");
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Use latitude and longitude, e.g. 52.52, 13.40",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Location from the system needs the permission; grant it through the own adb client, silently. */
    private void grantLocation() {
        final android.content.Context app = getApplicationContext();
        new Thread(() -> {
            try {
                if (Permissions.granted(app, Permissions.ADB)) {
                    tv.bestseat.launcher.switcher.AdbClient.shell(app,
                            "pm grant " + app.getPackageName() + " android.permission.ACCESS_COARSE_LOCATION", 5000);
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private void mainRows() {
        group(PAGE_HOME, "Home Screen", "Change tiles, favorites and the look of the home screen.");
        group(PAGE_SHELF, "Content Shelf", "Change what the Content Shelf shows above the favorites.");
        group(PAGE_SAVER, "Screensaver", "Choose what the screensaver shows and when it starts.");
        group(PAGE_CONTROL, "Control Center", "Choose and sort the tiles in the Control Center.");
        group(PAGE_SWITCHER, "App Switcher", "Change the bar of recently used apps.");
        group(PAGE_VPN, "VPN", "Show the VPN status and choose apps that ask for the VPN.");
        if (SmarthomeSummary.installed(this)) {
            group(PAGE_SMART, "Smarthome", "Show power, battery, lights and more from Smarthome TV next to the clock.");
        }
        section("Look");
        group(PAGE_APPEARANCE, "Appearance", "Choose a dark or light look, or let it switch by itself.");
        choiceRow("Font", Fonts.NAMES, () -> Prefs.font(this),
                i -> Prefs.setFont(this, i), "Choose the font for all launcher text.", "font");
        Switch reduce = Ui.toggle(this);
        reduce.setChecked(Prefs.reduceMotion(this));
        row("Reduce motion", reduce, "Fade apps, folders and the Control Center in and out instead of zooming.")
                .setOnClickListener(v -> {
                    Prefs.setReduceMotion(this, !Prefs.reduceMotion(this));
                    reduce.setChecked(Prefs.reduceMotion(this));
                });
        Switch blurAll = Ui.toggle(this);
        blurAll.setChecked(Prefs.blurEnabled(this));
        row("Blur effects", blurAll, "Blur backgrounds and panels; turn off to save graphics power.").setOnClickListener(v -> {
            Prefs.setBlurEnabled(this, !Prefs.blurEnabled(this));
            blurAll.setChecked(Prefs.blurEnabled(this));
        });
        Switch glass = Ui.toggle(this);
        glass.setChecked(Prefs.glass(this));
        LinearLayout glassRow = row("Glass", glass, "Give panels, menus, folders and the dock a glass edge and sheen.");
        glassRow.setTag("glass_toggle");
        glassRow.setOnClickListener(v -> {
            Prefs.setGlass(this, !Prefs.glass(this));
            // Neu aufbauen, damit die Seite selbst das neue Glas zeigt; Fokus bleibt auf der Zeile.
            focusAfterRecreate = "glass_toggle";
            recreate();
        });
        if (Glass.on) {
            // Regler: Links/Rechts in Fünferschritten (dispatchKeyEvent), wirkt auf alle Glasflächen.
            opacitySlider = new Slider(this, Prefs.glassOpacity(this));
            LinearLayout opacityRow = row("Glass opacity", opacitySlider,
                    "Press left or right to make glass clearer or more solid.");
            opacityRow.setTag("glass_opacity");
            android.view.View.OnFocusChangeListener f = opacityRow.getOnFocusChangeListener();
            opacityRow.setOnFocusChangeListener((v, has) -> {
                f.onFocusChange(v, has);
                opacitySlider.setFocusedLook(has);
            });
        } else {
            opacitySlider = null;
        }
        externalSettings();
        section("General");
        group(PAGE_BACKUP, "Backup", "Save or restore tiles, folders and settings.");
        group(PAGE_PERMISSIONS, "Permissions", "Check and allow what Best Seat needs.");
        group(PAGE_UPDATES, "Updates", "Look for a new version and install it.");
        row("Setup Assistant", null, "Run the first-start setup again.")
                .setOnClickListener(v -> startActivity(new Intent(HomeActivity.ACTION_SETUP)
                        .setClass(this, HomeActivity.class)));
        row("About", null, "See the version and credits.").setOnClickListener(v -> Dialogs.about(this));
    }

    private boolean updating;

    /** Settings > General > Updates. */
    private void updateRows() {
        section("Check");
        choiceRow("Check for updates", UpdateChecker.INTERVAL_NAMES, () -> Prefs.updateInterval(this),
                i -> Prefs.setUpdateInterval(this, i), "Choose how often Best Seat looks for a new version.", "upd_interval");
        TextView status = Ui.dimText(this, UpdateChecker.checking() ? "Checking\u2026"
                : Prefs.updateLastCheck(this) == 0L ? "Not checked yet"
                : UpdateChecker.available(this) ? "Update found" : "Up to date");
        LinearLayout check = row("Check now", status, "Look for a new version on GitHub now.");
        check.setTag("upd_check");
        check.setOnClickListener(v -> {
            if (UpdateChecker.checking()) return;
            status.setText("Checking\u2026");
            UpdateChecker.check(this, ok -> {
                if (isDestroyed()) return;
                if (!ok) Toast.makeText(this, "Could not reach GitHub", Toast.LENGTH_SHORT).show();
                if (PAGE_UPDATES.equals(page)) {
                    build();
                    focusTag("upd_check");
                }
            });
        });
        Switch notify = Ui.toggle(this);
        notify.setChecked(Prefs.updateNotify(this));
        row("Notify about updates", notify, "Show an update icon in the status pill when a new version is out.")
                .setOnClickListener(v -> {
                    Prefs.setUpdateNotify(this, !Prefs.updateNotify(this));
                    notify.setChecked(Prefs.updateNotify(this));
                });
        section("Version");
        row("Installed", Ui.dimText(this, UpdateChecker.installedVersion(this)), "The version running now.");
        if (UpdateChecker.available(this)) {
            TextView state = Ui.dimText(this, "\u203A");
            LinearLayout go = row("Update to " + Prefs.updateVersion(this), state,
                    "Download the new version from GitHub and install it.");
            go.setTag("upd_go");
            go.setOnClickListener(v -> {
                if (updating) return;
                updating = true;
                state.setText("0 %");
                UpdateChecker.update(this, pct -> state.setText(pct + " %"), ok -> {
                    if (ok) {
                        state.setText("Installing\u2026");
                    } else {
                        updating = false;
                        state.setText("Failed");
                        Toast.makeText(this, "Update failed. Check the connection.", Toast.LENGTH_LONG).show();
                    }
                });
            });
        }
        group(PAGE_CHANGELOG, "Changelog", "Read what changed in the latest versions.");
    }

    /** Release notes of the latest releases, one focusable row per line so the list scrolls. */
    private void changelogRows() {
        boolean any = false;
        try {
            org.json.JSONArray all = new org.json.JSONArray(Prefs.updateReleases(this));
            for (int i = 0; i < all.length(); i++) {
                org.json.JSONObject r = all.getJSONObject(i);
                section(r.optString("tag"));
                String notes = r.optString("notes").replace("\r", "");
                boolean lines = false;
                for (String line : notes.split("\n")) {
                    String t = line.replaceFirst("^[#*\\-\\s]+", "").trim();
                    if (t.isEmpty()) continue;
                    row(t, null, "Release notes of " + r.optString("tag") + ".");
                    lines = true;
                    any = true;
                }
                if (!lines) row("No notes.", null, "Release notes of " + r.optString("tag") + ".");
            }
        } catch (org.json.JSONException e) {
            any = false;
        }
        if (!any) row("Check for updates first.", null, "The changelog comes from GitHub.");
    }

    /** All permissions with their state; a missing one opens its system page or is granted via adb. */
    private void permissionRows() {
        section("Needed by Best Seat");
        for (int i = 0; i < Permissions.COUNT; i++) {
            final int p = i;
            boolean ok = Permissions.granted(this, p);
            LinearLayout r = row(Permissions.name(p), Ui.dimText(this, ok ? "Granted" : "Missing \u203A"),
                    Permissions.hint(p));
            r.setTag("perm:" + p);
            r.setOnClickListener(v -> {
                if (Permissions.granted(this, p)) return;
                Permissions.fix(this, p, () -> {
                    if (PAGE_PERMISSIONS.equals(page)) {
                        build();
                        focusTag("perm:" + p);
                    }
                });
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Back from a system page or dialog: show the new state.
        if (PAGE_PERMISSIONS.equals(page) && list != null) {
            android.view.View f = getCurrentFocus();
            Object tag = f != null ? f.getTag() : null;
            build();
            if (tag instanceof String) focusTag((String) tag);
        }
    }

    /** Einstellungen der Helfer-Apps verlinken; Apps, die auf dem TV fehlen, erscheinen nicht (W98). */
    private void externalSettings() {
        String[][] apps = {
                {Companions.AIRPLAY, "AirPlay", "Open the AirPlay settings."},
                {Companions.HUESYNC, "Ambience", "Open the Ambience settings."},
                {Companions.TVHELPER, "Best Seat Helper", "Open the Best Seat Helper settings."},
                {SmarthomeSummary.PACKAGE, "Smarthome TV", "Open the Smarthome TV settings."}};
        boolean any = false;
        for (String[] app : apps) {
            Intent launch = getPackageManager().getLeanbackLaunchIntentForPackage(app[0]);
            if (launch == null) launch = getPackageManager().getLaunchIntentForPackage(app[0]);
            if (launch == null) continue;
            if (!any) {
                section("External settings");
                any = true;
            }
            final Intent open = launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            row(app[1], Ui.dimText(this, "\u203A"), app[2]).setOnClickListener(v -> startActivity(open));
        }
    }

    private void group(String id, String label, String hintText) {
        LinearLayout r = row(label, Ui.dimText(this, "\u203A"), hintText);
        r.setTag("page:" + id);
        r.setOnClickListener(v -> {
            page = id;
            build();
        });
    }

    private void homeRows() {
        section("Layout");
        String[] columnNames = new String[Prefs.COLUMN_CHOICES.length];
        for (int i = 0; i < columnNames.length; i++) columnNames[i] = String.valueOf(Prefs.COLUMN_CHOICES[i]);
        choiceRow("Tiles per row", columnNames, () -> {
            int current = Prefs.columns(this);
            for (int i = 0; i < Prefs.COLUMN_CHOICES.length; i++) if (Prefs.COLUMN_CHOICES[i] == current) return i;
            return 0;
        }, i -> Prefs.setColumns(this, Prefs.COLUMN_CHOICES[i]), "Choose how many tiles fit in one row.", "columns");
        choiceRow("End of row behavior", Prefs.ROW_END_NAMES, () -> Prefs.rowEnd(this), i -> Prefs.setRowEnd(this, i),
                "Choose what right on the last tile or left on the first tile of a row does.", "row_end");

        Switch fav = Ui.toggle(this);
        fav.setChecked(Prefs.favorites(this));
        LinearLayout favRow = row("Favorites row", fav, "Keep the top row on its own bar and fill the Content Shelf only from it.");
        favRow.setTag("favorites");
        favRow.setOnClickListener(v -> {
            Prefs.setFavorites(this, !Prefs.favorites(this));
            rebuildKeeping(v);
        });
        choiceRow("Background", Prefs.BACKGROUND_NAMES, () -> Prefs.background(this),
                i -> Prefs.setBackground(this, i), "Choose what fills the background of the home screen.", "background");

        section("Tiles");
        Switch nonTv = Ui.toggle(this);
        nonTv.setChecked(Prefs.nonTvApps(this));
        row("Show phone apps", nonTv, "Show apps made for phones, too.").setOnClickListener(v -> {
            Prefs.setNonTvApps(this, !Prefs.nonTvApps(this));
            nonTv.setChecked(Prefs.nonTvApps(this));
        });

        Switch shine = Ui.toggle(this);
        shine.setChecked(Prefs.shine(this));
        row("Shine effect when focusing app", shine, "Let a soft light sweep across the selected app tile.").setOnClickListener(v -> {
            Prefs.setShine(this, !Prefs.shine(this));
            shine.setChecked(Prefs.shine(this));
        });

        Switch usbSpin = Ui.toggle(this);
        usbSpin.setChecked(Prefs.usbSpinner(this));
        row("Spinner on USB apps", usbSpin, "Show a spinner on missing USB apps. Off: the tile pulses.").setOnClickListener(v -> {
            Prefs.setUsbSpinner(this, !Prefs.usbSpinner(this));
            usbSpin.setChecked(Prefs.usbSpinner(this));
        });

        Switch settingsTile = Ui.toggle(this);
        settingsTile.setChecked(Prefs.settingsTile(this));
        row("Settings tile", settingsTile, "Show the Settings tile after the apps.").setOnClickListener(v -> {
            boolean show = !Prefs.settingsTile(this);
            Prefs.setSettingsTile(this, show);
            settingsTile.setChecked(show);
            if (!show) {
                // Ohne Kachel bleiben die Einstellungen nur über das Kontrollzentrum erreichbar.
                java.util.Set<String> h = Prefs.controlHidden(this);
                if (h.remove(ControlItems.HOME)) Prefs.setControlHidden(this, h);
                Toast.makeText(this, "Open these settings from the Control Center", Toast.LENGTH_LONG).show();
            }
        });

        Switch hiddenTile = Ui.toggle(this);
        hiddenTile.setChecked(Prefs.hiddenTile(this));
        LinearLayout hiddenTileRow = row("Hidden apps tile", hiddenTile, "Show the Hidden apps tile after the apps.");
        hiddenTileRow.setTag("hiddenTile");
        hiddenTileRow.setOnClickListener(v -> {
            Prefs.setHiddenTile(this, !Prefs.hiddenTile(this));
            rebuildKeeping(v);
        });
        if (!Prefs.hiddenTile(this)) {
            row("Hidden apps", Ui.dimText(this, "\u203A"), "Show or open the apps you hid from the home screen.")
                    .setOnClickListener(v -> startActivity(new Intent(HomeActivity.ACTION_HIDDEN)
                            .setClass(this, HomeActivity.class)));
        }

        section("Top bar");
        Switch clockSwitch = Ui.toggle(this);
        clockSwitch.setChecked(Prefs.showClock(this));
        row("Clock", clockSwitch, "Show the time next to the profile picture.").setOnClickListener(v -> {
            Prefs.setShowClock(this, !Prefs.showClock(this));
            clockSwitch.setChecked(Prefs.showClock(this));
        });
        hideSlider = new Slider(this, Prefs.topHideSeconds(this), 0, 30, false).zeroLabel("Never");
        LinearLayout hideRow = row("Fade out after", hideSlider,
                "Press left or right to set the seconds until the clock and infos fade. Never keeps them visible.");
        hideRow.setTag("top_hide");
        android.view.View.OnFocusChangeListener hf = hideRow.getOnFocusChangeListener();
        hideRow.setOnFocusChangeListener((v, has) -> {
            hf.onFocusChange(v, has);
            hideSlider.setFocusedLook(has);
        });
        // Slider: left/right in one-hour steps (dispatchKeyEvent), shifts all own clocks from TV time.
        offsetSlider = new Slider(this, Prefs.clockOffset(this), -12, 12, true);
        LinearLayout offsetRow = row("Time offset", offsetSlider,
                "Press left or right to shift the clocks by hours from TV time.");
        offsetRow.setTag("clock_offset");
        android.view.View.OnFocusChangeListener of = offsetRow.getOnFocusChangeListener();
        offsetRow.setOnFocusChangeListener((v, has) -> {
            of.onFocusChange(v, has);
            offsetSlider.setFocusedLook(has);
        });
        section("Apps");
        row("All Apps", Ui.dimText(this, "\u203A"), "See every app in one list, hidden ones too.")
                .setOnClickListener(v -> startActivity(new Intent(this, tv.bestseat.launcher.allapps.AllAppsActivity.class)));

        row("Refresh home screen", null, "Reload all apps and tile pictures.").setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.ACTION_REFRESH).setClass(this, HomeActivity.class));
            Toast.makeText(this, "Home screen reloaded", Toast.LENGTH_SHORT).show();
        });
    }

    private void shelfRows() {
        Switch shineShelf = Ui.toggle(this);
        shineShelf.setChecked(Prefs.shineShelf(this));
        row("Shine effect when focusing content tile", shineShelf, "Let a soft light sweep across the selected content tile.").setOnClickListener(v -> {
            Prefs.setShineShelf(this, !Prefs.shineShelf(this));
            shineShelf.setChecked(Prefs.shineShelf(this));
        });
        row("Content Shelf diagnostics", null, "Check which apps give content to the Content Shelf.")
                .setOnClickListener(v -> startActivity(new Intent(this, DiagnosticsActivity.class)));
    }

    /** App Switcher (aus der früheren App Switcher-App übernommen). */
    private void switcherRows() {
        Switch on = Ui.toggle(this);
        on.setChecked(tv.bestseat.launcher.switcher.SwitcherPrefs.isEnabled(this));
        row("App Switcher", on, "Turn the recent apps bar and Last app on or off.").setOnClickListener(v -> {
            boolean next = !tv.bestseat.launcher.switcher.SwitcherPrefs.isEnabled(this);
            tv.bestseat.launcher.switcher.SwitcherPrefs.setEnabled(this, next);
            on.setChecked(next);
        });
        Switch blur = Ui.toggle(this);
        blur.setChecked(tv.bestseat.launcher.switcher.SwitcherPrefs.isBlurEnabled(this));
        row("Blur background", blur, "Blur the app behind the bar instead of only darkening it.").setOnClickListener(v -> {
            boolean next = !tv.bestseat.launcher.switcher.SwitcherPrefs.isBlurEnabled(this);
            tv.bestseat.launcher.switcher.SwitcherPrefs.setBlurEnabled(this, next);
            blur.setChecked(next);
        });
        choiceRow("Style", tv.bestseat.launcher.switcher.SwitcherPrefs.STYLE_NAMES,
                () -> tv.bestseat.launcher.switcher.SwitcherPrefs.style(this),
                i -> tv.bestseat.launcher.switcher.SwitcherPrefs.setStyle(this, i),
                "Choose between the large cards and a bar with the apps side by side.", "switcher_style");
        LinearLayout hiddenRow = row("Hidden apps", Ui.dimText(this, "\u203A"), "Choose which apps never show up in the bar.");
        hiddenRow.setTag("page:" + PAGE_SWITCHER_HIDDEN);
        hiddenRow.setOnClickListener(v -> {
            page = PAGE_SWITCHER_HIDDEN;
            build();
        });
        row("Allow adb access", null, "Confirm the TV's debugging prompt once so the bar can show running apps and blur.")
                .setOnClickListener(v -> tv.bestseat.launcher.switcher.AdbAccess.request(this));
        row("Open App Switcher", null, "Show the recent apps bar now.").setOnClickListener(v ->
                startActivity(new Intent(this, tv.bestseat.launcher.switcher.SwitcherActivity.class)));
    }

    /** Settings > VPN: top-bar indicator and the apps that ask for the VPN. */
    private void vpnRows() {
        Switch vpn = Ui.toggle(this);
        vpn.setChecked(Prefs.showVpn(this));
        row("VPN indicator", vpn, "Show a VPN label at the top while the VPN is on.").setOnClickListener(v -> {
            Prefs.setShowVpn(this, !Prefs.showVpn(this));
            vpn.setChecked(Prefs.showVpn(this));
        });
        LinearLayout vpnAppsRow = row("Ask for VPN", Ui.dimText(this, "\u203A"),
                "Choose apps that offer to connect the VPN first when it is off.");
        vpnAppsRow.setTag("page:" + PAGE_VPN_APPS);
        vpnAppsRow.setOnClickListener(v -> {
            page = PAGE_VPN_APPS;
            build();
        });
    }

    /** Settings > Smarthome: indicator next to the clock and which infos from Smarthome TV it shows. */
    private void smartRows() {
        Switch on = Ui.toggle(this);
        on.setChecked(Prefs.showSmart(this));
        row("Smarthome indicator", on, "Show the chosen infos from Smarthome TV next to the clock.").setOnClickListener(v -> {
            Prefs.setShowSmart(this, !Prefs.showSmart(this));
            on.setChecked(Prefs.showSmart(this));
        });
        section("Show");
        // The provider may start Smarthome TV: ask off the UI thread, then fill in the rows.
        final String shownPage = page;
        new Thread(() -> {
            java.util.List<SmarthomeSummary.Item> items = SmarthomeSummary.query(this);
            runOnUiThread(() -> {
                if (!PAGE_SMART.equals(shownPage) || !PAGE_SMART.equals(page) || isFinishing()) return;
                java.util.Set<String> chosen = Prefs.smartKeys(this);
                if (items.isEmpty()) {
                    row("Nothing yet", null, "Open Smarthome TV and set up a service (Tibber, Hue, Anker ...).")
                            .setOnClickListener(v -> {
                                Intent open = SmarthomeSummary.launchIntent(this);
                                if (open != null) startActivity(open);
                            });
                    return;
                }
                for (SmarthomeSummary.Item item : items) {
                    Switch sw = Ui.toggle(this);
                    sw.setChecked(chosen.contains(item.key));
                    String now = item.text.isEmpty() ? (item.alert.isEmpty() ? "No problem" : item.alert) : item.text;
                    row(item.label, sw, "Now: " + now).setOnClickListener(v -> {
                        boolean next = !Prefs.smartKeys(this).contains(item.key);
                        Prefs.setSmartKey(this, item.key, next);
                        sw.setChecked(next);
                    });
                }
            });
        }).start();
    }

    /** Apps, die vor dem Start bei getrenntem VPN fragen (W127). Schalter an = fragen. */
    private void vpnAppsRows() {
        android.content.pm.PackageManager pm = getPackageManager();
        java.util.Map<String, String> apps = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String category : new String[] {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(query, 0)) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(getPackageName()) || pkg.equals(VpnGate.VPN_APP) || !seen.add(pkg)) continue;
                apps.put(ri.loadLabel(pm) + "\u0000" + pkg, pkg);
            }
        }
        java.util.Set<String> chosen = Prefs.vpnApps(this);
        for (java.util.Map.Entry<String, String> e : apps.entrySet()) {
            String pkg = e.getValue();
            String label = e.getKey().substring(0, e.getKey().indexOf('\u0000'));
            Switch sw = Ui.toggle(this);
            sw.setChecked(chosen.contains(pkg));
            LinearLayout r = row(label, sw, "Offer to connect the VPN before this app opens.");
            r.setOnClickListener(v -> {
                boolean next = !Prefs.vpnApps(this).contains(pkg);
                Prefs.setVpnApp(this, pkg, next);
                sw.setChecked(next);
            });
        }
    }

    /** Apps, die in der Leiste nie erscheinen (Blacklist). Schalter an = ausgeblendet. */
    private void switcherHiddenRows() {
        android.content.pm.PackageManager pm = getPackageManager();
        java.util.Map<String, String> apps = new java.util.TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String category : new String[] {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent query = new Intent(Intent.ACTION_MAIN).addCategory(category);
            for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(query, 0)) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
                apps.put(ri.loadLabel(pm) + "\u0000" + pkg, pkg);
            }
        }
        for (java.util.Map.Entry<String, String> e : apps.entrySet()) {
            String pkg = e.getValue();
            String label = e.getKey().substring(0, e.getKey().indexOf('\u0000'));
            Switch sw = Ui.toggle(this);
            sw.setChecked(tv.bestseat.launcher.switcher.SwitcherPrefs.isBlacklisted(this, pkg));
            LinearLayout r = row(label, sw, "Hide this app in the App Switcher.");
            r.setOnClickListener(v -> {
                boolean next = !tv.bestseat.launcher.switcher.SwitcherPrefs.isBlacklisted(this, pkg);
                tv.bestseat.launcher.switcher.SwitcherPrefs.setBlacklisted(this, pkg, next);
                sw.setChecked(next);
            });
        }
    }

    /** Kontrollzentrum: Kacheln ein-/ausblenden (OK) und verschieben (OK halten) (W12). */
    private void controlRows() {
        java.util.List<String> order = Prefs.controlOrder(this);
        java.util.Set<String> hidden = Prefs.controlHidden(this);
        for (String id : order) {
            boolean moving = id.equals(movingId);
            android.view.View value;
            if (moving) {
                value = Ui.dimText(this, "\u25B2\u25BC");
            } else {
                Switch sw = Ui.toggle(this);
                sw.setChecked(!hidden.contains(id) && ControlItems.available(this, id));
                value = sw;
            }
            boolean missing = !ControlItems.available(this, id);
            LinearLayout r = row(ControlItems.title(id), value, moving
                    ? "Move with up and down, then press OK."
                    : missing ? "Not available on this TV, so it is not shown."
                    : "Show or hide this tile. Hold OK to move it.");
            if (missing) r.setAlpha(0.45f);
            r.setTag("cc:" + id);
            r.setOnClickListener(v -> {
                if (movingId != null) {
                    movingId = null;
                    rebuildKeeping(v);
                    return;
                }
                if (missing) {
                    Toast.makeText(this, "Not available on this TV", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (id.equals(ControlItems.HOME) && !Prefs.settingsTile(this)
                        && !Prefs.controlHidden(this).contains(id)) {
                    Toast.makeText(this, "Needed while the Settings tile is hidden", Toast.LENGTH_SHORT).show();
                    return;
                }
                java.util.Set<String> h = Prefs.controlHidden(this);
                if (!h.contains(id) && h.size() >= ControlItems.IDS.length - 1) {
                    Toast.makeText(this, "Keep at least one tile", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!h.remove(id)) h.add(id);
                Prefs.setControlHidden(this, h);
                rebuildKeeping(v);
            });
            r.setOnLongClickListener(v -> {
                movingId = id;
                rebuildKeeping(v);
                return true;
            });
        }
        row("Reset Control Center", null, "Bring back all tiles in their first order.").setOnClickListener(v -> {
            movingId = null;
            Prefs.resetControl(this);
            build();
        });
    }

    /** Verschieben im Kontrollzentrum-Bereich: hoch/runter tauscht, OK/Zurück beendet. */
    private boolean moveControl(int delta) {
        java.util.List<String> order = Prefs.controlOrder(this);
        int i = order.indexOf(movingId);
        int j = i + delta;
        if (i < 0 || j < 0 || j >= order.size()) return true;
        order.remove(i);
        order.add(j, movingId);
        Prefs.setControlOrder(this, order);
        build();
        focusTag("cc:" + movingId);
        return true;
    }

    /** Regler „Glass opacity“ auf der Hauptseite (nur mit Glass), sonst null. */
    private Slider opacitySlider;
    /** Slider "Time offset" on the Home Screen page, else null. */
    private Slider offsetSlider;
    /** Slider "Fade out after" on the Home Screen page, else null. */
    private Slider hideSlider;
    /** Hour sliders of the Appearance page (Automatic by time), else null. */
    private Slider lightFromSlider;
    private Slider darkFromSlider;

    @Override
    public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        int code = event.getKeyCode();
        android.view.View focusedRow = getCurrentFocus();
        if (opacitySlider != null && focusedRow != null && "glass_opacity".equals(focusedRow.getTag())
                && (code == android.view.KeyEvent.KEYCODE_DPAD_LEFT || code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                int step = code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ? 5 : -5;
                opacitySlider.setValue(opacitySlider.value() + step);
                Prefs.setGlassOpacity(this, opacitySlider.value());
                Glass.opacity = opacitySlider.value();
            }
            return true;
        }
        if (hideSlider != null && focusedRow != null && "top_hide".equals(focusedRow.getTag())
                && (code == android.view.KeyEvent.KEYCODE_DPAD_LEFT || code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                hideSlider.setValue(hideSlider.value() + (code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1));
                Prefs.setTopHideSeconds(this, hideSlider.value());
            }
            return true;
        }
        if (offsetSlider != null && focusedRow != null && "clock_offset".equals(focusedRow.getTag())
                && (code == android.view.KeyEvent.KEYCODE_DPAD_LEFT || code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                offsetSlider.setValue(offsetSlider.value() + (code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1));
                Prefs.setClockOffset(this, offsetSlider.value());
            }
            return true;
        }
        if (focusedRow != null && PAGE_APPEARANCE.equals(page)
                && (code == android.view.KeyEvent.KEYCODE_DPAD_LEFT || code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
            Slider hs = "hour_light".equals(focusedRow.getTag()) ? lightFromSlider
                    : "hour_dark".equals(focusedRow.getTag()) ? darkFromSlider : null;
            if (hs != null) {
                if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
                    hs.setValue(hs.value() + (code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1));
                    if (hs == lightFromSlider) Prefs.setLightFrom(this, hs.value());
                    else Prefs.setDarkFrom(this, hs.value());
                }
                return true;
            }
        }
        if (code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT && movingId == null && focusedRow instanceof LinearLayout
                && focusedRow.getParent() == list && opensSubpage((LinearLayout) focusedRow)) {
            // Right arrow opens a sub page like OK does.
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                focusedRow.performClick();
            }
            return true;
        }
        if (movingId != null && event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
            if (code == android.view.KeyEvent.KEYCODE_DPAD_UP) return moveControl(-1);
            if (code == android.view.KeyEvent.KEYCODE_DPAD_DOWN) return moveControl(1);
            if (code == android.view.KeyEvent.KEYCODE_DPAD_LEFT || code == android.view.KeyEvent.KEYCODE_DPAD_RIGHT) return true;
        }
        if (movingId == null && event.getAction() == android.view.KeyEvent.ACTION_DOWN
                && (code == android.view.KeyEvent.KEYCODE_DPAD_DOWN || code == android.view.KeyEvent.KEYCODE_DPAD_UP)) {
            // Alle Menüs laufen durch: vom letzten Eintrag nach unten zum ersten, vom ersten nach oben zum letzten (W97).
            android.view.View first = null, last = null;
            for (int i = 0; i < list.getChildCount(); i++) {
                android.view.View v = list.getChildAt(i);
                if (!v.isFocusable() || v.getVisibility() != android.view.View.VISIBLE) continue;
                if (first == null) first = v;
                last = v;
            }
            android.view.View cur = getCurrentFocus();
            if (first != null && last != null && first != last) {
                if (code == android.view.KeyEvent.KEYCODE_DPAD_DOWN && cur == last) {
                    first.requestFocus();
                    // Ganz nach oben, damit der Abschnittstitel über der ersten Zeile (z. B. „Layout“) sichtbar bleibt.
                    scroll.post(() -> scroll.scrollTo(0, 0));
                    return true;
                }
                if (code == android.view.KeyEvent.KEYCODE_DPAD_UP && cur == first) {
                    last.requestFocus();
                    return true;
                }
            }
        }
        if (code == android.view.KeyEvent.KEYCODE_BACK && (movingId != null || page != null)) {
            if (event.getAction() == android.view.KeyEvent.ACTION_UP) {
                if (movingId != null) {
                    String id = movingId;
                    movingId = null;
                    build();
                    focusTag("cc:" + id);
                } else if (PAGE_CHOICE.equals(page)) {
                    closeChoice();
                } else {
                    String was = page;
                    page = PAGE_SWITCHER_HIDDEN.equals(was) ? PAGE_SWITCHER
                            : PAGE_CHANGELOG.equals(was) ? PAGE_UPDATES
                            : PAGE_VPN_APPS.equals(was) ? PAGE_VPN : null;
                    build();
                    focusTag("page:" + was);
                }
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    /** True for rows that end in the chevron (sub page or choice list). */
    private static boolean opensSubpage(LinearLayout row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            android.view.View c = row.getChildAt(i);
            if (c instanceof TextView && ((TextView) c).getText().toString().trim().endsWith("\u203A")) return true;
        }
        return false;
    }

    private void focusTag(String tag) {
        for (int i = 0; i < list.getChildCount(); i++) {
            if (tag.equals(list.getChildAt(i).getTag())) {
                list.getChildAt(i).requestFocus();
                return;
            }
        }
    }

    /** Schoner-Einstellungen; Thema und Uhr nur, wenn sie zur gewählten Quelle passen. */
    private void saverRows() {
        int source = Prefs.saverSource(this);
        section("Content");
        choiceRow("Screensaver", Prefs.SAVER_NAMES, () -> Prefs.saverSource(this),
                i -> Prefs.setSaverSource(this, i), "Choose what the screensaver shows.", "saver_source");

        if (source == Prefs.SAVER_PHOTOS) {
            String[] topics = new String[SaverSources.PHOTO_TOPICS.length];
            for (int i = 0; i < topics.length; i++) topics[i] = SaverSources.PHOTO_TOPICS[i][0];
            choiceRow("Photo topic", topics, () -> Prefs.saverTopic(this), i -> Prefs.setSaverTopic(this, i),
                    "Choose which kind of photos to show.", "saver_topic");
        }

        String[] delays = new String[Prefs.SAVER_DELAYS.length];
        for (int i = 0; i < delays.length; i++) delays[i] = delayText(Prefs.SAVER_DELAYS[i]);
        choiceRow("Start after", delays, () -> {
            int current = Prefs.saverDelay(this);
            for (int i = 0; i < Prefs.SAVER_DELAYS.length; i++) if (Prefs.SAVER_DELAYS[i] == current) return i;
            return 0;
        }, i -> Prefs.setSaverDelay(this, Prefs.SAVER_DELAYS[i]),
                "Choose how long to wait without input before the screensaver starts.", "saver_delay");
        Switch inApps = Ui.toggle(this);
        inApps.setChecked(Prefs.saverInApps(this));
        row("Start in idle apps", inApps, "Start the screensaver when an app sits idle without playing.")
                .setOnClickListener(v -> {
                    Prefs.setSaverInApps(this, !Prefs.saverInApps(this));
                    inApps.setChecked(Prefs.saverInApps(this));
                });

        if (source != Prefs.SAVER_CLOCK || source == Prefs.SAVER_AERIALS) section("Overlays");
        if (source != Prefs.SAVER_CLOCK) {
            Switch clock = Ui.toggle(this);
            clock.setChecked(Prefs.saverClock(this));
            row("Clock on screensaver", clock, "Show the time over videos and photos.").setOnClickListener(v -> {
                Prefs.setSaverClock(this, !Prefs.saverClock(this));
                clock.setChecked(Prefs.saverClock(this));
            });
        }

        if (source == Prefs.SAVER_AERIALS) {
            Switch place = Ui.toggle(this);
            place.setChecked(Prefs.saverLocation(this));
            row("Location on screensaver", place, "Show where each aerial video was filmed.").setOnClickListener(v -> {
                Prefs.setSaverLocation(this, !Prefs.saverLocation(this));
                place.setChecked(Prefs.saverLocation(this));
            });
        }

        section("Preview");
        row("Start screensaver now", null, "Preview the screensaver now.")
                .setOnClickListener(v -> startActivity(new Intent(this, ScreensaverActivity.class)));
    }

    // ---------------------------------------------------------------- Sicherung (W34)

    private void backupRows() {
        TextView last = Ui.dimText(this, "\u2026");
        LinearLayout save = row("Back up now", last,
                "Save tiles, folders, settings and images to the TV's Downloads folder.");
        save.setTag("backup_save");
        save.setOnClickListener(v -> {
            last.setText("Saving\u2026");
            new Thread(() -> {
                String error = null;
                try {
                    Backup.save(this);
                } catch (Exception e) {
                    error = e.getMessage();
                }
                String result = error;
                String when = Backup.lastBackup(this);
                runOnUiThread(() -> {
                    last.setText(when != null ? when : "No backup");
                    Toast.makeText(this, result == null ? "Backup saved" : "Backup failed: " + result,
                            Toast.LENGTH_LONG).show();
                });
            }).start();
        });
        LinearLayout restore = row("Restore backup", null,
                "Replace the current layout and settings with the saved backup.");
        restore.setOnClickListener(v -> confirmRestore());
        new Thread(() -> {
            String when = Backup.lastBackup(this);
            runOnUiThread(() -> last.setText(when != null ? when : "No backup"));
        }).start();
    }

    private void confirmRestore() {
        Dialogs.Panel p = Dialogs.alert(this, "Restore backup?", "Your current layout and settings will be replaced.");
        LinearLayout cancel = Dialogs.alertButton(this, p, "Cancel", () -> { });
        Dialogs.alertButton(this, p, "Restore", () -> new Thread(() -> {
            String error = null;
            try {
                Backup.restore(this);
            } catch (Exception e) {
                error = e.getMessage();
            }
            String result = error;
            runOnUiThread(() -> {
                if (result != null) {
                    Toast.makeText(this, "Restore failed: " + result, Toast.LENGTH_LONG).show();
                    return;
                }
                Toast.makeText(this, "Backup restored", Toast.LENGTH_SHORT).show();
                // Neu starten, damit alle Seiten das wiederhergestellte Layout laden.
                Intent home = new Intent(this, HomeActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(home);
                list.postDelayed(() -> android.os.Process.killProcess(android.os.Process.myPid()), 800);
            });
        }).start());
        p.dialog.show();
        cancel.requestFocus();
    }

    private static String delayText(int minutes) {
        return minutes <= 0 ? "Never" : minutes + " min";
    }

    /** Liste neu aufbauen und den Fokus auf der Zeile mit demselben Tag lassen. */
    private void rebuildKeeping(android.view.View focused) {
        Object tag = focused.getTag();
        build();
        if (tag != null) focusTag(tag.toString());
    }

    private LinearLayout row(String label, android.view.View value, String hintText) {
        LinearLayout row = Ui.row(this);
        // tvOS-Liste: Zeilen 64 px hoch, Schritt 80 px.
        row.setMinimumHeight(Ui.dp(this, 33));
        row.setPadding(Ui.dp(this, 14), Ui.dp(this, 4), Ui.dp(this, 14), Ui.dp(this, 4));
        row.addView(Ui.text(this, label, 17, Ui.TEXT, true), Ui.fill());
        if (value != null) row.addView(value);
        android.view.View.OnFocusChangeListener base = row.getOnFocusChangeListener();
        row.setOnFocusChangeListener((v, has) -> {
            base.onFocusChange(v, has);
            if (has) hint.setText(hintText);
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 7);
        list.addView(row, lp);
        return row;
    }
}
