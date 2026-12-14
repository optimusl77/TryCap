package dev.trycap.mixin;

import dev.trycap.Overlay;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
	/** Per-frame gizmo collection is active here; gizmos emitted now get drawn this frame. */
	@Inject(method = "renderLevel", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/debug/DebugRenderer;emitGizmos(Lnet/minecraft/client/renderer/culling/Frustum;DDDF)V",
		shift = At.Shift.AFTER))
	private void trycap$emitGizmos(CallbackInfo ci) {
		Overlay.emit();
	}
}
