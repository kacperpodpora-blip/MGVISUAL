package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;

public class KeystrokesElement extends HudElement {
    public KeystrokesElement() {
        super("keystrokes", "Keystrokes", true, 0.01f, 0.62f);
    }

    @Override
    public boolean prepare(MinecraftClient mc, boolean preview) {
        width = 64;
        height = 78;
        return true;
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, Config.Module m) {
        GameOptions o = mc.options;
        key(ctx, m, "W", 22, 0, 20, 20, o.forwardKey.isPressed());
        key(ctx, m, "A", 0, 22, 20, 20, o.leftKey.isPressed());
        key(ctx, m, "S", 22, 22, 20, 20, o.backKey.isPressed());
        key(ctx, m, "D", 44, 22, 20, 20, o.rightKey.isPressed());
        key(ctx, m, "LPM " + Cps.left(), 0, 44, 31, 20, o.attackKey.isPressed());
        key(ctx, m, "PPM " + Cps.right(), 33, 44, 31, 20, o.useKey.isPressed());
        key(ctx, m, "━━━━", 0, 66, 64, 12, o.jumpKey.isPressed());
    }

    private void key(DrawContext ctx, Config.Module m, String label, int x, int y, int w, int h, boolean down) {
        Config c = Config.get();
        int accent = Colors.forModule(m, (x + y) * 0.002f);
        int bg = down ? Colors.alpha(accent, 0.85f) : Colors.alpha(0x101018, m.background ? c.bgAlpha : 0);
        Draw.round(ctx, x, y, w, h, c.radius, bg);
        float s = label.length() > 4 && w < 40 ? 0.75f : 1f;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x + w / 2f, y + h / 2f, 0);
        ctx.getMatrices().scale(s, s, 1);
        Draw.text(ctx, label, -Draw.width(label) / 2, -4, down ? 0xFF101018 : accent);
        ctx.getMatrices().pop();
    }
}
