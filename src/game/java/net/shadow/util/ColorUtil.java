package net.shadow.util;

public class ColorUtil {
    public static int hsbToRgb(float hue, float saturation, float brightness) {
        if (saturation == 0.0f) {
            int value = (int) (brightness * 255.0f + 0.5f);
            return 0xFF000000 | (value << 16) | (value << 8) | value;
        }

        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        int sector = (int) h;
        float fraction = h - sector;
        float p = brightness * (1.0f - saturation);
        float q = brightness * (1.0f - saturation * fraction);
        float t = brightness * (1.0f - (saturation * (1.0f - fraction)));

        float r;
        float g;
        float b;
        switch (sector) {
            case 0:
                r = brightness;
                g = t;
                b = p;
                break;
            case 1:
                r = q;
                g = brightness;
                b = p;
                break;
            case 2:
                r = p;
                g = brightness;
                b = t;
                break;
            case 3:
                r = p;
                g = q;
                b = brightness;
                break;
            case 4:
                r = t;
                g = p;
                b = brightness;
                break;
            default:
                r = brightness;
                g = p;
                b = q;
                break;
        }

        int red = (int) (r * 255.0f + 0.5f);
        int green = (int) (g * 255.0f + 0.5f);
        int blue = (int) (b * 255.0f + 0.5f);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }
}
