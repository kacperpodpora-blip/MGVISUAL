package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Armor HUD oraz przedmioty w rekach. */
public class ItemsElement extends HudElement {
    private final EquipmentSlot[] slots;
    private final List<ItemStack> stacks = new ArrayList<>();

    public ItemsElement(String id, String name, boolean on, float x, float y, EquipmentSlot... slots) {
        super(id, name, on, x, y);
        this.slots = slots;
    }

    @Override
    public boolean prepare(MinecraftClient mc, boolean preview) {
        stacks.clear();
        for (EquipmentSlot slot : slots) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (!s.isEmpty()) stacks.add(s);
        }
        if (stacks.isEmpty() && preview) {
            stacks.add(new ItemStack(Items.DIAMOND_HELMET));
            stacks.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
        }
        width = 58;
        height = stacks.size() * 18 + 4;
        return !stacks.isEmpty();
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, Config.Module m) {
        int y = 2;
        for (ItemStack s : stacks) {
            ctx.drawItem(s, 4, y);
            ctx.drawStackOverlay(mc.textRenderer, s, 4, y);
            if (s.isDamageable()) {
                float left = 1f - (float) s.getDamage() / s.getMaxDamage();
                int color = Colors.mix(0xFFFF4040, 0xFF50FF70, left);
                Draw.text(ctx, Math.round(left * 100) + "%", 25, y + 4, color);
            } else {
                Draw.text(ctx, "x" + s.getCount(), 25, y + 4, Colors.forModule(m, y * 0.005f));
            }
            y += 18;
        }
    }
}
