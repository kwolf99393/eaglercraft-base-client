package net.shadow.util;

public final class ColorUtil {
    private ColorUtil() {}

    public static int hsbToRgb(float hue, float sat, float bri) {
        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        int sector = (int) h;
        float f = h - sector;

        float p = bri * (1.0f - sat);
        float q = bri * (1.0f - sat * f);
        float t = bri * (1.0f - sat * (1.0f - f));

        float r, g, b;
        switch (sector) {
            case 0:  r = bri; g = t;   b = p;   break;
            case 1:  r = q;   g = bri; b = p;   break;
            case 2:  r = p;   g = bri; b = t;   break;
            case 3:  r = p;   g = q;   b = bri; break;
            case 4:  r = t;   g = p;   b = bri; break;
            default: r = bri; g = p;   b = q;   break;
        }

        return 0xFF000000
                | ((int) (r * 255.0f + 0.5f) << 16)
                | ((int) (g * 255.0f + 0.5f) << 8)
                |  (int) (b * 255.0f + 0.5f);
    }
}
