package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/** Lista linii: efekty mikstur, lista modulow. */
public class ListElement extends HudElement {
    private final BiFunction<MinecraftClient, Boolean, List<String>> source;
    private List<String> lines = new ArrayList<>();

    public ListElement(String id, String name, boolean on, float x, float y,
                       BiFunction<MinecraftClient, Boolean, List<String>> source) {
        super(id, name, on, x, y);
        this.source = source;
    }

    @Override
    public boolean prepare(MinecraftClient mc, boolean preview) {
        lines = source.apply(mc, preview);
        width = 0;
        for (String s : lines) width = Math.max(width, Draw.width(s) + 10);
        height = lines.size() * 11 + 4;
        return !lines.isEmpty();
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, Config.Module m) {
        for (int i = 0; i < lines.size(); i++) {
            Draw.text(ctx, lines.get(i), 5, 3 + i * 11, Colors.forModule(m, i * 0.07f));
        }
    }
}
