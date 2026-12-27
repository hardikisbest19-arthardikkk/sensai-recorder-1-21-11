 package com.sensai.recorder.mixin;

import com.sensai.recorder.SensaiRecorderClient;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderTickCounter.Dynamic.class)
public abstract class RenderTickCounterMixin {
    @Shadow private float lastFrameDuration;
    @Shadow private float tickDelta;

    @Inject(method = "beginRenderTick(J)I", at = @At("HEAD"), cancellable = true)
    private void sensai$fixedDelta(long timeMillis, CallbackInfoReturnable<Integer> cir) {
        if (!SensaiRecorderClient.recording) {
            return;
        }
        // 120 FPS equivalent fixed frame step over 20 TPS game ticks
        float fixedStep = 20.0f / 120.0f;
        this.lastFrameDuration = fixedStep;
        this.tickDelta = (this.tickDelta + fixedStep) % 1.0f;
        cir.setReturnValue(1);
    }
}
