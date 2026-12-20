package com.uragiri.keys;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/** 裏切りスキルごとのキー割り当てを追加し、押すと /trigger sk_xxx を送るクライアント用MOD。 */
public class UragiriKeysClient implements ClientModInitializer {
    // データパック側の trigger 目的名 sk_<id> と対応
    private static final String[] IDS = {
        "lockon", "zombie", "randomtp", "invisibility",
        "scatter", "gag", "deathsentence", "merchant", "buff"
    };
    private static final String CATEGORY = "category.uragiri_keys";

    public static final KeyBinding[] KEYS = new KeyBinding[IDS.length];

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(CooldownHud::render);
        for (int i = 0; i < IDS.length; i++) {
            KEYS[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.uragiri_keys." + IDS[i], InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (int i = 0; i < IDS.length; i++) {
                while (KEYS[i].wasPressed()) {
                    if (client.player != null && client.currentScreen == null) {
                        client.player.networkHandler.sendChatCommand("trigger sk_" + IDS[i]);
                    }
                }
            }
        });
    }
}
