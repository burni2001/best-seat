package tv.bestseat.launcher;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;

/**
 * Text and icon colour chosen from the picture behind the Control Center (blurred Home screen) plus the tint
 * of panel and tiles on top. The Control Center uses it when it opens; Home uses it for the clock while the
 * focus moves between favourites, so both show the same colour.
 */
final class TextTone {

    /** Above this brightness (0..1) of the surface behind the text it turns dark; white is the rule. */
    static final float DARK_TEXT_ABOVE = 0.74f;

    /**
     * Light design with glass: the white glass tint grows with the opacity, so judging the tint-mixed brightness
     * would turn dark text on earlier and earlier. Judge the picture itself instead: above this brightness of
     * the picture the text is dark (until opacity 55, where it is always dark).
     */
    static final float DARK_TEXT_ABOVE_PICTURE = 0.54f;

    private TextTone() {
    }

    /** 1 = white text and icons, 2 = dark, 0 = no picture or light glass from opacity 55: keep the theme colours. */
    static int choose(Bitmap shot) {
        if (shot == null || shot.getWidth() < 8 || shot.getHeight() < 8) return 0;
        // Light design: from opacity 55 the glass tiles are so light that dark text always wins (theme colours).
        if (Ui.light && Glass.on && Glass.opacity >= 55) return 0;
        // Only where the Control Center sits: the tiles at the right edge, below the pill
        // (238.75 dp wide of 960 dp, from about 14 % to 58 % of the height).
        double sum = 0;
        int n = 0;
        int x0 = Math.round(shot.getWidth() * 0.73f), x1 = Math.round(shot.getWidth() * 0.98f);
        int y0 = Math.round(shot.getHeight() * 0.14f), y1 = Math.round(shot.getHeight() * 0.58f);
        for (int ix = 0; ix < 16; ix++) {
            for (int iy = 0; iy < 12; iy++) {
                int px = shot.getPixel(x0 + (x1 - x0) * ix / 15, y0 + (y1 - y0) * iy / 11);
                sum += luma(px);
                n++;
            }
        }
        float l = (float) (sum / n);
        final float picture = l;
        if (Ui.light && Glass.on) {
            Log.i("Launcher", "text colour: picture " + picture + " (dark above " + DARK_TEXT_ABOVE_PICTURE
                    + "), opacity " + Glass.opacity);
            return picture > DARK_TEXT_ABOVE_PICTURE ? 2 : 1;
        }
        if (Glass.on) {
            int tint = Ui.glassTint();
            float a = Glass.alpha(Color.alpha(tint)) / 255f;
            l = l * (1f - a) + luma(tint) * a;
        } else {
            // Panel tint over the picture (blur on), then the tile colour over that.
            float pa = Ui.light ? 150 / 255f : 120 / 255f;
            float pl = Ui.light ? luma(Color.rgb(238, 240, 244)) : luma(Color.rgb(28, 30, 36));
            l = l * (1f - pa) + pl * pa;
            float ra = Color.alpha(Ui.ROW) / 255f;
            l = l * (1f - ra) + luma(Ui.ROW) * ra;
        }
        Log.i("Launcher", "text colour: brightness " + l + " (dark above " + DARK_TEXT_ABOVE + "), picture " + picture);
        return l > DARK_TEXT_ABOVE ? 2 : 1;
    }

    private static float luma(int color) {
        return (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
    }
}
