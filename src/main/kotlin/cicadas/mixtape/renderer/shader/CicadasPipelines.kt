package cicadas.mixtape.renderer.shader

import cicadas.mixtape.renderer.CicadasRenderer
import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.renderer.RenderPipelines

object CicadasPipelines {
    @JvmField
    val POSITION_COLOR_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.POSITION_COLOR_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/position_color"))
            .withFragmentShader(CicadasRenderer.id("core/position_color"))
            .withVertexShader(CicadasRenderer.id("core/position_color"))
            .build()
    )

    @JvmField
    val POSITION_TEXTURE_COLOR_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.POSITION_TEXTURE_COLOR_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/position_texture_color"))
            .withFragmentShader(CicadasRenderer.id("core/position_texture_color"))
            .withVertexShader(CicadasRenderer.id("core/position_texture_color"))
            .build()
    )

    @JvmField
    val LINES_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.LINES_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/lines"))
            .withFragmentShader(CicadasRenderer.id("core/lines"))
            .withVertexShader(CicadasRenderer.id("core/lines"))
            .build()
    )

    @JvmField
    val ITEMS_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.ITEMS_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/items"))
            .withFragmentShader(CicadasRenderer.id("core/items"))
            .withVertexShader(CicadasRenderer.id("core/items"))
            .build()
    )

    @JvmField
    val GLINT_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.GLINT_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/glint"))
            .withFragmentShader(CicadasRenderer.id("core/position_texture_color"))
            .withVertexShader(CicadasRenderer.id("core/position_texture_color"))
            .build()
    )

    @JvmField
    val RECT_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.RECT_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/rect"))
            .withFragmentShader(CicadasRenderer.id("core/rect"))
            .withVertexShader(CicadasRenderer.id("core/rect"))
            .build()
    )

    @JvmField
    val SHADOW_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.SHADOW_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/shadow"))
            .withFragmentShader(CicadasRenderer.id("core/shadow"))
            .withVertexShader(CicadasRenderer.id("core/rect"))
            .build()
    )

    @JvmField
    val TEXTURE_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.TEXTURE_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/texture"))
            .withFragmentShader(CicadasRenderer.id("core/texture"))
            .withVertexShader(CicadasRenderer.id("core/texture"))
            .build()
    )

    @JvmField
    val BLUR_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.BLUR_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/blur"))
            .withFragmentShader(CicadasRenderer.id("core/blur"))
            .withVertexShader(CicadasRenderer.id("core/rect"))
            .build()
    )

    @JvmField
    val LIQUID_GLASS = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.LIQUID_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/liquid_glass"))
            .withFragmentShader(CicadasRenderer.id("core/liquid_glass"))
            .withVertexShader(CicadasRenderer.id("core/rect"))
            .build()
    )

    @JvmField
    val MSDF_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.MSDF_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/msdf"))
            .withFragmentShader(CicadasRenderer.id("core/msdf"))
            .withVertexShader(CicadasRenderer.id("core/msdf"))
            .build()
    )

    @JvmField
    val KAWASE_UP_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.KAWASE_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/kawase_up"))
            .withFragmentShader(CicadasRenderer.id("post/kawase_up"))
            .withVertexShader(CicadasRenderer.id("post/kawase"))
            .build()
    )

    @JvmField
    val KAWASE_DOWN_PIPELINE = RenderPipelines.register(
        RenderPipeline.builder(CicadasSnippets.KAWASE_SNIPPET)
            .withLocation(CicadasRenderer.id("pipeline/kawase_down"))
            .withFragmentShader(CicadasRenderer.id("post/kawase_down"))
            .withVertexShader(CicadasRenderer.id("post/kawase"))
            .build()
    )
}