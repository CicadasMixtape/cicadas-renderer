package cicadas.mixtape.renderer.font

import cicadas.mixtape.renderer.CicadasRenderer
import com.mojang.blaze3d.vertex.BufferBuilder
import kotlinx.serialization.json.Json
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import org.joml.Matrix4f
import java.awt.Color

class MsdfFont private constructor(
    private val texture: AbstractTexture,
    private val atlas: MsdfData.AtlasData,
    private val metrics: MsdfData.MetricsData,
    private val glyphs: Map<Int, MsdfGlyph>
) {
    private val thickness = 0.05f

    companion object {
        @JvmStatic
        fun build(id: Identifier): MsdfFont {
            val json = Json { ignoreUnknownKeys = true }
            val id = id.withPrefix("fonts/")
            val stream = CicadasRenderer.stream(id.withSuffix(".json"))
            val texture = CicadasRenderer.texture(id.withSuffix(".png"))
            val data = json.decodeFromString<MsdfData>(stream.readAllBytes().decodeToString())
            val glyphs = data.glyphs.associate { it.unicode to MsdfGlyph(it, data.atlas.width, data.atlas.height) }
            return MsdfFont(texture, data.atlas, data.metrics, glyphs)
        }
    }

    fun applyGlyphs(
        builder: BufferBuilder,
        matrix4f: Matrix4f,
        text: Component,
        size: Float,
        x: Float,
        y: Float,
        color: Color
    ): Int {
        var offsetX = x
        var offsetY = y + getHeight(size)
        var count = 0

        text.visualOrderText.accept { _, style, code ->
            if (code == '\n'.code) {
                offsetX = x
                offsetY += getHeight(size) + (size * 0.1f)
                return@accept true
            }

            val glyph = glyphs[code]
            val textColor = style.color
            val currentColor = if (style.isEmpty || textColor == null) {
                color
            } else {
                val r = ARGB.red(textColor.value)
                val g = ARGB.green(textColor.value)
                val b = ARGB.blue(textColor.value)
                Color(r, g, b, color.alpha)
            }

            if (glyph == null) return@accept true

            offsetX += glyph.apply(builder, matrix4f, size, offsetX, offsetY, currentColor) + getThickness(size)
            count += 4

            true
        }

        return count
    }

    fun getFont(size: Float) = Font(this, size)

    fun getWidth(text: Component, size: Float): Float {
        var width = 0f
        var lineWidth = 0f

        text.visualOrderText.accept { _, _, code ->
            if (code == '\n'.code) {
                width = maxOf(width, lineWidth)
                lineWidth = 0f
                return@accept true
            }

            val glyph = glyphs[code] ?: return@accept true
            lineWidth += (glyph.advance * size) + getThickness(size)
            true
        }

        return maxOf(width, lineWidth)
    }

    fun getWidth(text: String, size: Float) = getWidth(Component.literal(text), size)

    fun getHeight(size: Float) = (metrics.lineHeight + metrics.descender - 0.2f) * size

    fun textureView() = texture.textureView

    fun distanceRange() = atlas.distanceRange

    fun thickness() = thickness

    private fun getThickness(size: Float) = thickness * 0.5f * size
}