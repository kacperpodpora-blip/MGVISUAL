package pl.mg.visuals;

import java.awt.Color;

public final class Colors {
    public static int hsb(float[] c) {
        return 0xFF000000 | Color.HSBtoRGB(c[0], c[1], c[2]);
    }

    public static int alpha(int argb, float a) {
        return ((int) (Math.max(0, Math.min(1, a)) * 255) << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Kolor akcentu; offset przesuwa fale (np. kolejne linie tekstu). */
    public static int accent(float offset) {
        Config c = Config.get();
        float time = (System.currentTimeMillis() % 1_000_000L) / 1000f * c.speed;
        float wave = (float) (Math.sin((time + offset) * Math.PI * 2) * 0.5 + 0.5);
        return switch (c.mode) {
            case STATIC -> hsb(c.color1);
            case GRADIENT -> mix(hsb(c.color1), hsb(c.color2), wave);
            case RAINBOW -> 0xFF000000 | Color.HSBtoRGB(time + offset, 0.65f, 1f);
            case PULSE -> {
                float p = (float) (Math.sin(time * Math.PI * 2) * 0.25 + 0.75);
                yield hsb(new float[]{c.color1[0], c.color1[1], c.color1[2] * p});
            }
            case ASTOLFO -> 0xFF000000 | Color.HSBtoRGB(0.55f + wave * 0.38f, 0.5f, 1f);
        };
    }

    public static int forModule(Config.Module m, float offset) {
        return m.ownColor ? hsb(m.color) : accent(offset);
    }
}
