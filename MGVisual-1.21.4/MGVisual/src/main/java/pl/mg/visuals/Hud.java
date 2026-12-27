package pl.mg.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Hud {
    public static final List<HudElement> ELEMENTS = new ArrayList<>();

    static {
        ELEMENTS.add(new TextElement("watermark", "Znak wodny", "MG", true, 0.01f, 0.01f,
                mc -> "Visual | " + mc.getSession().getUsername()));
        ELEMENTS.add(new TextElement("fps", "FPS", "FPS: ", true, 0.01f, 0.08f,
                mc -> String.valueOf(mc.getCurrentFps())));
        ELEMENTS.add(new TextElement("ping", "Ping", "Ping: ", true, 0.01f, 0.15f, Hud::ping));
        ELEMENTS.add(new TextElement("cps", "CPS", "CPS: ", false, 0.01f, 0.43f,
                mc -> Cps.left() + " | " + Cps.right()));
        ELEMENTS.add(new TextElement("coords", "Koordynaty", "XYZ: ", true, 0.01f, 0.22f,
                mc -> mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ()));
        ELEMENTS.add(new TextElement("direction", "Kierunek", "Kierunek: ", false, 0.01f, 0.29f, Hud::direction));
        ELEMENTS.add(new TextElement("speed", "Prędkość", "BPS: ", false, 0.01f, 0.36f, mc -> {
            double dx = mc.player.getX() - mc.player.prevX;
            double dz = mc.player.getZ() - mc.player.prevZ;
            return String.format("%.2f", Math.sqrt(dx * dx + dz * dz) * 20);
        }));
        ELEMENTS.add(new TextElement("clock", "Zegar", "Godzina: ", false, 0.5f, 0.01f,
                mc -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))));
        ELEMENTS.add(new TextElement("day", "Dzień świata", "Dzień: ", false, 0.5f, 0.08f,
                mc -> String.valueOf(mc.world.getTimeOfDay() / 24000L)));
        ELEMENTS.add(new TextElement("biome", "Biom", "Biom: ", false, 0.5f, 0.15f,
                mc -> mc.world.getBiome(mc.player.getBlockPos()).getKey()
                        .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("?")));
        ELEMENTS.add(new TextElement("server", "Adres serwera", "IP: ", false, 0.68f, 0.01f, mc -> {
            ServerInfo s = mc.getCurrentServerEntry();
            return s == null ? "singleplayer" : s.address;
        }));
        ELEMENTS.add(new TextElement("session", "Czas sesji", "Sesja: ", false, 0.5f, 0.22f, mc -> {
            long t = (System.currentTimeMillis() - MGVisualClient.sessionStart) / 1000;
            return String.format("%d:%02d:%02d", t / 3600, t / 60 % 60, t % 60);
        }));
        ELEMENTS.add(new TextElement("memory", "Pamięć RAM", "RAM: ", false, 0.5f, 0.29f, mc -> {
            Runtime r = Runtime.getRuntime();
            return (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB";
        }));
        ELEMENTS.add(new TextElement("totems", "Licznik totemów", "Totemy: ", false, 0.99f, 0.62f, mc -> {
            int n = 0;
            for (int i = 0; i < mc.player.getInventory().size(); i++) {
                var stack = mc.player.getInventory().getStack(i);
                if (stack.isOf(Items.TOTEM_OF_UNDYING)) n += stack.getCount();
            }
            return String.valueOf(n);
        }));
        ELEMENTS.add(new ItemsElement("armor", "Armor HUD", true, 0.99f, 0.95f,
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET));
        ELEMENTS.add(new ItemsElement("hands", "Przedmioty w rękach", false, 0.88f, 0.95f,
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND));
        ELEMENTS.add(new ListElement("potions", "Efekty mikstur", true, 0.99f, 0.35f, Hud::potions));
        ELEMENTS.add(new ListElement("modulelist", "Lista modułów", false, 0.99f, 0.01f, (mc, preview) -> {
            List<String> names = new ArrayList<>();
            for (HudElement e : ELEMENTS) {
                if (!e.id.equals("modulelist") && Config.get().module(e).enabled) names.add(e.name);
            }
            names.sort(Comparator.comparingInt(Draw::width).reversed());
            return names;
        }));
        ELEMENTS.add(new KeystrokesElement());
        ELEMENTS.add(new TargetElement());
    }

    private static String ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return "-";
        PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return e == null ? "-" : e.getLatency() + " ms";
    }

    private static String direction(MinecraftClient mc) {
        String[] names = {"Południe (+Z)", "Zachód (-X)", "Północ (-Z)", "Wschód (+X)"};
        return names[Math.floorMod(Math.round(mc.player.getYaw() / 90f), 4)];
    }

    private static List<String> potions(MinecraftClient mc, boolean preview) {
        List<String> out = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            int sec = e.getDuration() / 20;
            String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
            out.add(e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time);
        }
        if (out.isEmpty() && preview) out.add("Szybkość 2  1:30");
        return out;
    }

    public static int[] position(DrawContext ctx, HudElement e, Config.Module m) {
        int x = Math.round(m.x * Math.max(0, ctx.getScaledWindowWidth() - e.width * m.scale));
        int y = Math.round(m.y * Math.max(0, ctx.getScaledWindowHeight() - e.height * m.scale));
        return new int[]{x, y};
    }

    public static void renderAll(DrawContext ctx, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config c = Config.get();
        for (HudElement e : ELEMENTS) {
            Config.Module m = c.module(e);
            if (!m.enabled || !e.prepare(mc, preview)) continue;
            int[] p = position(ctx, e, m);
            ctx.getMatrices().push();
            ctx.getMatrices().translate(p[0], p[1], 0);
            ctx.getMatrices().scale(m.scale, m.scale, 1);
            // keystrokes rysuje tla pojedynczych klawiszy
            if (!(e instanceof KeystrokesElement) && m.background) {
                Draw.round(ctx, 0, 0, e.width, e.height, c.radius, Colors.alpha(0x101018, c.bgAlpha));
                if (c.accentBar) ctx.fill(0, c.radius, 2, e.height - c.radius, Colors.forModule(m, 0));
            }
            e.draw(ctx, mc, m);
            ctx.getMatrices().pop();
        }
    }
}
