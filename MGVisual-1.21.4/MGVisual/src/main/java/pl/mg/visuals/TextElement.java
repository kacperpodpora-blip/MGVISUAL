package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Function;

/** Element "Etykieta: wartosc". */
public class TextElement extends HudElement {
    private final String label;
    private final Function<MinecraftClient, String> value;
    private String current = "";

    public TextElement(String id, String name, String label, boolean on, float x, float y,
                       Function<MinecraftClient, String> value) {
        super(id, name, on, x, y);
        this.label = label;
        this.value = value;
    }

    @Override
    public boolean prepare(MinecraftClient mc, boolean preview) {
        current = value.apply(mc);
        width = Draw.width(label + current) + 10;
        height = 14;
        return true;
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, Config.Module m) {
        Draw.text(ctx, label, 5, 3, Colors.forModule(m, 0));
        Draw.text(ctx, current, 5 + Draw.width(label), 3, 0xFFFFFFFF);
    }
}
