package fuzs.horseexpert.common.client.renderer.pipeline;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import fuzs.horseexpert.common.HorseExpert;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public final class ModRenderPipelines {
    /**
     * @see net.minecraft.client.renderer.rendertype.RenderTypes#ARMOR_CUTOUT_NO_CULL
     */
    private static final Function<Identifier, RenderType> ARMOR_TRANSLUCENT = Util.memoize(texture -> {
        RenderSetup state = RenderSetup.builder(ModRenderPipelines::armorTranslucentPipeline)
                .withTexture("Sampler0", texture)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
        return RenderType.create(HorseExpert.id("armor_translucent").toString(), state);
    });

    /**
     * The glint is rendered together with the base geometry in a single pass, so the base texture keeps masking it; a
     * separate glint overlay cannot work under OIT, since it relies on the base pass depth for masking.
     *
     * @see net.minecraft.client.renderer.rendertype.RenderTypes#armorCutoutNoCullGlint(Identifier)
     */
    private static final Function<Identifier, RenderType> ARMOR_TRANSLUCENT_GLINT = Util.memoize(texture -> {
        RenderSetup state = RenderSetup.builder(ModRenderPipelines::armorTranslucentGlintPipeline)
                .withTexture("Sampler0", texture)
                .withTexture("GlintSampler", ItemFeatureRenderer.ENCHANTED_GLINT_ARMOR)
                .setTextureTransform(TextureTransform.ARMOR_ENTITY_GLINT_TEXTURING)
                .useLightmap()
                .useOverlay()
                .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
                .affectsCrumbling()
                .sortOnUpload()
                .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                .createRenderSetup();
        return RenderType.create(HorseExpert.id("armor_translucent_glint").toString(), state);
    });

    private ModRenderPipelines() {
        // NO-OP
    }

    /**
     * Similar to the vanilla pipeline, but with translucent blending to keep the monocle texture transparent. The OIT
     * stage pipelines are required since the render type is routed to the improved transparency phase; mirrors
     * {@link RenderPipelines#entity(RenderPipelines.EntityParameters)}, but without an overlay sampler.
     *
     * @see RenderPipelines#entity(RenderPipelines.EntityParameters)
     */
    public static RenderPipeline armorTranslucentPipeline(@Nullable OitStage stage) {
        return RenderPipelines.dynamicPipeline(stage,
                HorseExpert.id("armor_translucent").toString(),
                (@Nullable OitStage oitStage) -> {
                    RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withVertexShader("core/entity")
                            .withFragmentShader("core/entity")
                            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                            .withShaderDefine("NO_OVERLAY")
                            .withCull(false);
                    return RenderPipelines.finishDynamicPipeline(builder,
                            "armor_translucent",
                            true,
                            oitStage,
                            (RenderPipeline.Builder nonOitBuilder) -> {
                                nonOitBuilder.withShaderDefine("PER_FACE_LIGHTING")
                                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                                        .withDepthStencilState(DepthStencilState.DEFAULT);
                            },
                            null,
                            (RenderPipeline.Builder oitAccumulateBuilder) -> {
                                oitAccumulateBuilder.withShaderDefine("PER_FACE_LIGHTING")
                                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2);
                            },
                            HorseExpert.MOD_ID);
                });
    }

    /**
     * Combined base + glint armor pipeline, mirroring the vanilla armor cutout glint variant, but with translucent
     * blending. The OIT stage pipelines use the custom entity glint shader and add the glint snippet for accumulation.
     *
     * @see RenderPipelines#entity(RenderPipelines.EntityParameters)
     */
    public static RenderPipeline armorTranslucentGlintPipeline(@Nullable OitStage stage) {
        return RenderPipelines.dynamicPipeline(stage,
                HorseExpert.id("armor_translucent_glint").toString(),
                (@Nullable OitStage oitStage) -> {
                    RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                            .withVertexShader("core/entity")
                            .withFragmentShader(HorseExpert.id("core/armor_entity_glint"))
                            .withBindGroupLayout(BindGroupLayouts.LIGHTING)
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                            .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                            .withPrimitiveTopology(PrimitiveTopology.QUADS)
                            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                            .withShaderDefine("NO_OVERLAY")
                            .withCull(false);
                    return RenderPipelines.finishDynamicPipeline(builder,
                            "armor_translucent_glint",
                            true,
                            oitStage,
                            (RenderPipeline.Builder nonOitBuilder) -> {
                                nonOitBuilder.withSnippet(RenderPipelines.GLINT_SNIPPET)
                                        .withShaderDefine("PER_FACE_LIGHTING")
                                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                                        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                                        .withDepthStencilState(DepthStencilState.DEFAULT);
                            },
                            null,
                            (RenderPipeline.Builder oitAccumulateBuilder) -> {
                                oitAccumulateBuilder.withSnippet(RenderPipelines.GLINT_SNIPPET)
                                        .withShaderDefine("PER_FACE_LIGHTING")
                                        .withBindGroupLayout(BindGroupLayouts.SAMPLER2);
                            },
                            HorseExpert.MOD_ID);
                });
    }

    /**
     * @see net.minecraft.client.renderer.rendertype.RenderTypes#armorCutoutNoCull(Identifier)
     */
    public static RenderType armorTranslucent(Identifier texture) {
        return ARMOR_TRANSLUCENT.apply(texture);
    }

    /**
     * @see net.minecraft.client.renderer.rendertype.RenderTypes#armorCutoutNoCullGlint(Identifier)
     */
    public static RenderType armorTranslucentGlint(Identifier texture) {
        return ARMOR_TRANSLUCENT_GLINT.apply(texture);
    }
}
