package tv.bestseat.launcher;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

/**
 * Read-only look of Best Seat (light/dark, glass) for companion apps such as Best Seat Helper,
 * so their screens match the settings. One row: light, glass, opacity (0 or 1, 0 or 1, 0..100).
 */
public final class ThemeProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
            String sortOrder) {
        android.content.Context c = getContext();
        MatrixCursor cursor = new MatrixCursor(new String[] {"light", "glass", "opacity"});
        cursor.addRow(new Object[] {Prefs.isLight(c) ? 1 : 0, Prefs.glass(c) ? 1 : 0,
                Prefs.glassOpacity(c)});
        return cursor;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
