package endupdate.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import endupdate.EndUpdate;
import net.minecraft.client.renderer.RenderPipelines;

/** The sky over the End, painted by assets/endupdate/shaders/core/end_sky.fsh. */
public final class EndSky {
	public static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET, RenderPipelines.GLOBALS_SNIPPET, RenderPipelines.FOG_SNIPPET)
			.withLocation(EndUpdate.id("pipeline/end_sky"))
			.withVertexShader(EndUpdate.id("core/end_sky"))
			.withFragmentShader(EndUpdate.id("core/end_sky"))
			.withSampler("Sampler0")
			.withDepthWrite(false)
			.withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
			.build();

	private EndSky() {
	}
}
