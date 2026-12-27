package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public abstract class HudElement {
    public final String id;
    public final String name;
    public final boolean defaultEnabled;
    public final float defaultX, defaultY;
    public int width, height;

    protected HudElement(String id, String name, boolean on, float x, float y) {
        this.id = id;
        this.name = name;
        this.defaultEnabled = on;
        this.defaultX = x;
        this.defaultY = y;
    }

    /** Zbiera dane i ustawia width/height. false = nie ma czego pokazac. */
    public abstract boolean prepare(MinecraftClient mc, boolean preview);

    /** Rysuje tresc w punkcie (0,0). */
    public abstract void draw(DrawContext ctx, MinecraftClient mc, Config.Module m);
}
