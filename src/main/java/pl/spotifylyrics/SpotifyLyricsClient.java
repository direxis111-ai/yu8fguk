package pl.spotifylyrics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SpotifyLyricsClient implements ClientModInitializer {
    private static KeyBinding open;

    @Override
    public void onInitializeClient() {
        Config.load();
        SpotifyService.start();
        open = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.spotifylyrics.settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.misc"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (open.wasPressed()) mc.setScreen(new SettingsScreen()); });
        HudRenderCallback.EVENT.register((c, tick) -> {
            if (!(MinecraftClient.getInstance().currentScreen instanceof SettingsScreen)) Hud.render(c, false);
        });
        WorldText.init();
    }
}
