package com.sensai.recorder.mixin;

import com.sensai.recorder.SensaiRecorderClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow
    public abstract net.minecraft.client.gl.Framebuffer getFramebuffer();

    @Inject(method = "render(Z)V", at = @At("TAIL"))
    private void sensai$captureFrame(boolean tick, CallbackInfo ci) {
        if (!SensaiRecorderClient.recording || SensaiRecorderClient.outputDir == null) {
            return;
        }
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (client.world == null) {
            return;
        }
        String fileName = String.format("frame_%06d.png", SensaiRecorderClient.frameIndex++);
        File target = SensaiRecorderClient.outputDir.resolve(fileName).toFile();
        ScreenshotRecorder.saveScreenshot(
                client.runDirectory,
                fileName,
                this.getFramebuffer(),
                text -> {}
        );
        File defaultShot = new File(new File(client.runDirectory, "screenshots"), fileName);
        if (defaultShot.exists() && !target.exists()) {
            defaultShot.renameTo(target);
        }
    }
}
