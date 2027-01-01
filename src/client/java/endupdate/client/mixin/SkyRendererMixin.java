package endupdate.client.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import endupdate.client.EndSky;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draws the vanilla End sky box with our shader instead of the static texture. */
@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
	@ModifyArg(method = "renderEndSky", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderPass;setPipeline(Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V"), require = 0)
	private RenderPipeline endupdate$paintSky(RenderPipeline vanilla) {
		return EndSky.PIPELINE;
	}

	/** The vanilla flash is a low-resolution sprite that would sit on top of the painted sky; its light on the ground stays. */
	@Inject(method = "renderEndFlash", at = @At("HEAD"), cancellable = true, require = 0)
	private void endupdate$hideFlash(CallbackInfo ci) {
		ci.cancel();
	}
}
