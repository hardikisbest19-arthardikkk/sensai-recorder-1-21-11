package com.sensai.recorder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;

public class SensaiRecorderClient implements ClientModInitializer {
    public static boolean recording = false;
    public static int frameIndex = 0;
    public static Path outputDir = null;

    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.sensai-recorder.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.sensai-recorder"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                recording = !recording;
                if (recording) {
                    frameIndex = 0;
                    outputDir = client.runDirectory.toPath()
                            .resolve("sensai_frames")
                            .resolve("session_" + System.currentTimeMillis());
                    outputDir.toFile().mkdirs();
                    sendStatus(client, "Sensai Recorder: ON (" + outputDir.getFileName() + ")");
                } else {
                    sendStatus(client, "Sensai Recorder: OFF (frames: " + frameIndex + ")");
                }
            }
        });
    }

    private void sendStatus(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), true);
        }
    }
}
