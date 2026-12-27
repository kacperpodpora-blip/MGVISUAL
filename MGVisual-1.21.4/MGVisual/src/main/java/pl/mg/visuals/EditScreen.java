package pl.mg.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Przeciaganie elementow myszka, kolko = rozmiar, PPM = wylacz. */
public class EditScreen extends Screen {
    private HudElement dragging;
    private double grabX, grabY;
    private int screenW, screenH;

    public EditScreen() {
        super(Text.literal("Edycja HUD"));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        screenW = ctx.getScaledWindowWidth();
        screenH = ctx.getScaledWindowHeight();
        Hud.renderAll(ctx, true);

        for (HudElement e : Hud.ELEMENTS) {
            Config.Module m = Config.get().module(e);
            if (!m.enabled || e.width == 0) continue;
            int[] p = Hud.position(ctx, e, m);
            boolean hover = e == dragging || (dragging == null && inside(e, m, p, mouseX, mouseY));
            ctx.drawBorder(p[0], p[1], (int) (e.width * m.scale), (int) (e.height * m.scale),
                    hover ? Colors.accent(0) : 0x60FFFFFF);
        }

        String help = "Przeciągnij = przesuń | Kółko = rozmiar | PPM = wyłącz | ESC = zapisz";
        Draw.text(ctx, help, (width - Draw.width(help)) / 2, height / 2 - 24, 0xFFFFFFFF);
    }

    private boolean inside(HudElement e, Config.Module m, int[] p, double mx, double my) {
        return mx >= p[0] && mx <= p[0] + e.width * m.scale && my >= p[1] && my <= p[1] + e.height * m.scale;
    }

    private HudElement at(double mx, double my) {
        for (int i = Hud.ELEMENTS.size() - 1; i >= 0; i--) {
            HudElement e = Hud.ELEMENTS.get(i);
            Config.Module m = Config.get().module(e);
            if (!m.enabled || e.width == 0) continue;
            float x = m.x * Math.max(0, screenW - e.width * m.scale);
            float y = m.y * Math.max(0, screenH - e.height * m.scale);
            if (inside(e, m, new int[]{Math.round(x), Math.round(y)}, mx, my)) return e;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        HudElement e = at(mouseX, mouseY);
        if (e == null) return super.mouseClicked(mouseX, mouseY, button);
        Config.Module m = Config.get().module(e);
        if (button == 1) {
            m.enabled = false;
        } else if (button == 0) {
            dragging = e;
            grabX = mouseX - m.x * Math.max(0, screenW - e.width * m.scale);
            grabY = mouseY - m.y * Math.max(0, screenH - e.height * m.scale);
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging == null) return false;
        Config.Module m = Config.get().module(dragging);
        float freeW = Math.max(1, screenW - dragging.width * m.scale);
        float freeH = Math.max(1, screenH - dragging.height * m.scale);
        m.x = (float) Math.max(0, Math.min(1, (mouseX - grabX) / freeW));
        m.y = (float) Math.max(0, Math.min(1, (mouseY - grabY) / freeH));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        HudElement e = at(mouseX, mouseY);
        if (e != null) {
            Config.Module m = Config.get().module(e);
            m.scale = Math.max(0.5f, Math.min(2f, m.scale + (float) Math.signum(vertical) * 0.1f));
        }
        return true;
    }

    @Override
    public void close() {
        client.setScreen(new MenuScreen());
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
