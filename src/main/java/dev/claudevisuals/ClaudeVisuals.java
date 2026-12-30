package dev.claudevisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClaudeVisuals implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        Hud.register();
        Sfx.register();
        Effects.register();
        SkyImage.register();
        MiniMap.register();
        Sfx.registerMusic();
        WorldFx.register();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.claudevisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("claudevisuals", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen(null));
            }
            // Заменяем ванильное главное меню своим
            if (client.getOverlay() == null && client.currentScreen != null
                    && client.currentScreen.getClass() == TitleScreen.class) {
                client.setScreen(new HomeScreen());
            }
        });
    }
}
