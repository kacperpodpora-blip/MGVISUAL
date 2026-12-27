package pl.mg.visuals;

public enum ColorMode {
    STATIC("Jeden kolor"),
    GRADIENT("Gradient"),
    RAINBOW("Tęcza"),
    PULSE("Pulsowanie"),
    ASTOLFO("Róż-błękit");

    public final String label;

    ColorMode(String label) { this.label = label; }

    public ColorMode next() { return values()[(ordinal() + 1) % values().length]; }
}
