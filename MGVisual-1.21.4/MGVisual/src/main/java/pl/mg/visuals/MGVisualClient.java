package pl.mg.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MGVisualClient implements ClientModInitializer {
    public static long sessionStart = System.currentTimeMillis();

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mgvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.mgvisual"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mgvisual.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "category.mgvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            while (toggle.wasPressed()) {
                Config.get().hudVisible = !Config.get().hudVisible;
                Config.save();
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                sessionStart = System.currentTimeMillis());

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            Cps.update(mc);
            if (mc.player == null || mc.world == null || !Config.get().hudVisible) return;
            if (mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
            if (mc.currentScreen instanceof EditScreen) return;
            Hud.renderAll(ctx, false);
        });
    }
}
