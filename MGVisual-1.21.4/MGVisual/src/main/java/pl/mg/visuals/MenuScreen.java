package pl.mg.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private static final int W = 360, H = 232, LIST_W = 140, ROW = 15;
    private static int tab = 0;
    private static HudElement selected = Hud.ELEMENTS.get(0);
    private static int scroll = 0;

    private record Hit(int x, int y, int w, int h, Consumer<Float> action, boolean slider) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private final List<Hit> hits = new ArrayList<>();
    private Hit dragging;
    private int left, top;

    public MenuScreen() {
        super(Text.literal("MGVisual"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x70000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        hits.clear();
        left = (width - W) / 2;
        top = (height - H) / 2;

        Draw.round(ctx, left, top, W, H, 8, 0xF014141C);
        Draw.text(ctx, "MGVISUAL", left + 10, top + 9, Colors.accent(0));
        button(ctx, "Moduły", left + 92, top + 5, 52, tab == 0, () -> tab = 0);
        button(ctx, "Wygląd", left + 148, top + 5, 52, tab == 1, () -> tab = 1);
        button(ctx, "Edytuj HUD", left + W - 76, top + 5, 68, false, () -> client.setScreen(new EditScreen()));
        ctx.fill(left + 8, top + 24, left + W - 8, top + 25, Colors.alpha(Colors.accent(0.2f), 0.6f));

        if (tab == 0) modulesTab(ctx);
        else styleTab(ctx);
    }

    private void modulesTab(DrawContext ctx) {
        Config c = Config.get();
        int visible = (H - 36) / ROW;
        scroll = Math.max(0, Math.min(scroll, Hud.ELEMENTS.size() - visible));
        for (int i = 0; i < visible && i + scroll < Hud.ELEMENTS.size(); i++) {
            HudElement e = Hud.ELEMENTS.get(i + scroll);
            Config.Module m = c.module(e);
            int y = top + 30 + i * ROW;
            if (e == selected) Draw.round(ctx, left + 8, y, LIST_W, ROW - 1, 3, 0xFF2A2A3A);
            Draw.text(ctx, e.name, left + 13, y + 3, m.enabled ? 0xFFFFFFFF : 0xFF808090);
            add(left + 8, y, LIST_W - 24, ROW, v -> selected = e, false);
            Draw.round(ctx, left + LIST_W - 12, y + 3, 16, 8, 4, m.enabled ? Colors.accent(i * 0.03f) : 0xFF404050);
            Draw.round(ctx, left + LIST_W - (m.enabled ? 3 : 11), y + 4, 6, 6, 3, 0xFFFFFFFF);
            add(left + LIST_W - 14, y, 20, ROW, v -> {
                m.enabled = !m.enabled;
                selected = e;
            }, false);
        }

        Config.Module m = c.module(selected);
        int x = left + LIST_W + 20, w = W - LIST_W - 30, y = top + 32;
        Draw.text(ctx, selected.name, x, y, Colors.forModule(m, 0));
        y += 14;
        button(ctx, "Włączony: " + yes(m.enabled), x, y, w, m.enabled, () -> m.enabled = !m.enabled);
        y += 18;
        button(ctx, "Tło: " + yes(m.background), x, y, w, m.background, () -> m.background = !m.background);
        y += 18;
        slider(ctx, "Rozmiar " + String.format("%.2fx", m.scale), x, y, w, (m.scale - 0.5f) / 1.5f, null,
                v -> m.scale = 0.5f + v * 1.5f);
        y += 16;
        button(ctx, "Własny kolor: " + yes(m.ownColor), x, y, w, m.ownColor, () -> m.ownColor = !m.ownColor);
        y += 18;
        if (m.ownColor) picker(ctx, x, y, w, m.color);
    }

    private void styleTab(DrawContext ctx) {
        Config c = Config.get();
        int x = left + 12, w = 160, y = top + 32;
        button(ctx, "Tryb: " + c.mode.label, x, y, w, true, () -> c.mode = c.mode.next());
        y += 20;
        Draw.text(ctx, "Kolor 1", x, y, Colors.hsb(c.color1));
        picker(ctx, x, y + 11, w, c.color1);
        y += 62;
        Draw.text(ctx, "Kolor 2 (gradient)", x, y, Colors.hsb(c.color2));
        picker(ctx, x, y + 11, w, c.color2);
        y += 64;
        Draw.text(ctx, "Gotowe motywy", x, y, 0xFFB0B0C0);
        float[][] presets = {{0.75f, 0.52f}, {0.98f, 0.08f}, {0.55f, 0.66f}, {0.33f, 0.47f}, {0.90f, 0.75f}, {0.12f, 0.02f}};
        for (int i = 0; i < presets.length; i++) {
            float[] p = presets[i];
            int px = x + i * 27;
            int a = Color.HSBtoRGB(p[0], 0.65f, 1f), b = Color.HSBtoRGB(p[1], 0.65f, 1f);
            ctx.fill(px, y + 11, px + 12, y + 23, 0xFF000000 | a);
            ctx.fill(px + 12, y + 11, px + 24, y + 23, 0xFF000000 | b);
            add(px, y + 11, 24, 12, v -> {
                c.color1 = new float[]{p[0], 0.65f, 1f};
                c.color2 = new float[]{p[1], 0.65f, 1f};
                c.mode = ColorMode.GRADIENT;
            }, false);
        }

        x = left + 190;
        y = top + 32;
        slider(ctx, "Szybkość animacji", x, y, w, c.speed, null, v -> c.speed = v);
        y += 16;
        slider(ctx, "Krycie tła " + Math.round(c.bgAlpha * 100) + "%", x, y, w, c.bgAlpha, null, v -> c.bgAlpha = v);
        y += 16;
        slider(ctx, "Zaokrąglenie " + c.radius, x, y, w, c.radius / 8f, null, v -> c.radius = Math.round(v * 8));
        y += 20;
        button(ctx, "Cień tekstu: " + yes(c.textShadow), x, y, w, c.textShadow, () -> c.textShadow = !c.textShadow);
        y += 18;
        button(ctx, "Pasek akcentu: " + yes(c.accentBar), x, y, w, c.accentBar, () -> c.accentBar = !c.accentBar);
        y += 18;
        button(ctx, "Cały HUD: " + yes(c.hudVisible), x, y, w, c.hudVisible, () -> c.hudVisible = !c.hudVisible);
        y += 30;
        button(ctx, "Przywróć domyślne", x, y, w, false, Config::reset);
    }

    private static String yes(boolean b) {
        return b ? "TAK" : "NIE";
    }

    private void add(int x, int y, int w, int h, Consumer<Float> action, boolean slider) {
        hits.add(new Hit(x, y, w, h, action, slider));
    }

    private void button(DrawContext ctx, String label, int x, int y, int w, boolean active, Runnable run) {
        Draw.round(ctx, x, y, w, 15, 4, active ? 0xFF34344A : 0xFF22222E);
        if (active) ctx.fill(x + 4, y + 14, x + w - 4, y + 15, Colors.accent(x * 0.002f));
        Draw.text(ctx, label, x + (w - Draw.width(label)) / 2, y + 4, 0xFFFFFFFF);
        add(x, y, w, 15, v -> run.run(), false);
    }

    /** colors == null: zwykly suwak, inaczej pasek koloru. */
    private void slider(DrawContext ctx, String label, int x, int y, int w, float value,
                        float[][] colors, Consumer<Float> set) {
        int labelW = colors == null ? 90 : 12;
        Draw.text(ctx, label, x, y + 2, 0xFFD0D0E0);
        int bx = x + labelW, bw = w - labelW;
        if (colors == null) {
            Draw.round(ctx, bx, y + 4, bw, 4, 2, 0xFF303040);
            Draw.round(ctx, bx, y + 4, Math.max(2, (int) (bw * value)), 4, 2, Colors.accent(0));
        } else {
            for (int i = 0; i < bw; i++) {
                float[] col = colors[i * (colors.length - 1) / Math.max(1, bw - 1)];
                ctx.fill(bx + i, y + 3, bx + i + 1, y + 10, Colors.hsb(col));
            }
        }
        int knob = bx + (int) ((bw - 2) * value);
        ctx.fill(knob, y + 1, knob + 2, y + 12, 0xFFFFFFFF);
        add(bx, y, bw, 12, set, true);
    }

    private void picker(DrawContext ctx, int x, int y, int w, float[] hsb) {
        String[] labels = {"H", "S", "B"};
        for (int channel = 0; channel < 3; channel++) {
            float[][] steps = new float[64][];
            for (int i = 0; i < 64; i++) {
                float[] col = hsb.clone();
                col[channel] = i / 63f * (channel == 0 ? 0.999f : 1f);
                steps[i] = col;
            }
            int ch = channel;
            slider(ctx, labels[ch], x, y + ch * 16, w, hsb[ch], steps,
                    v -> hsb[ch] = ch == 0 ? v * 0.999f : v);
        }
    }

    private void apply(Hit hit, double mouseX) {
        float v = (float) Math.max(0, Math.min(1, (mouseX - hit.x()) / (hit.w() - 1)));
        hit.action().accept(v);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (Hit hit : hits) {
                if (hit.contains(mouseX, mouseY)) {
                    if (hit.slider()) dragging = hit;
                    apply(hit, mouseX);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null) {
            apply(dragging, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
