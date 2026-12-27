package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Nazwa i zdrowie istoty pod celownikiem. */
public class TargetElement extends HudElement {
    private String name = "";
    private float hp, max, shown = 1f;

    public TargetElement() {
        super("target", "Target HUD", true, 0.5f, 0.64f);
    }

    @Override
    public boolean prepare(MinecraftClient mc, boolean preview) {
        if (mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity e && !e.isInvisible()) {
            name = e.getName().getString();
            hp = e.getHealth();
            max = e.getMaxHealth();
        } else if (preview) {
            name = "Zombie";
            hp = 14;
            max = 20;
        } else {
            return false;
        }
        width = Math.max(110, Draw.width(name) + 14);
        height = 32;
        return true;
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, Config.Module m) {
        float target = max > 0 ? Math.min(1f, hp / max) : 0;
        shown += (target - shown) * 0.15f;
        Draw.text(ctx, name, 6, 5, 0xFFFFFFFF);
        Draw.text(ctx, String.format("%.1f HP", hp), 6, 15, 0xFFB0B0C0);
        Draw.round(ctx, 6, 26, width - 12, 3, 1, 0xFF30303C);
        Draw.round(ctx, 6, 26, Math.max(1, (int) ((width - 12) * shown)), 3, 1, Colors.forModule(m, 0));
    }
}
