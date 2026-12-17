@file:Suppress("unchecked_cast", "cast_never_succeeds")
package cicadas.mixtape.renderer.utility.render

import cicadas.mixtape.renderer.api.addVertex
import cicadas.mixtape.renderer.api.level
import cicadas.mixtape.renderer.api.mainTarget
import cicadas.mixtape.renderer.api.mc
import cicadas.mixtape.renderer.api.mul
import cicadas.mixtape.renderer.api.player
import cicadas.mixtape.renderer.api.screenSize
import cicadas.mixtape.renderer.batching.BatchRenderer
import cicadas.mixtape.renderer.batching.Batched
import cicadas.mixtape.renderer.context.UIContext
import cicadas.mixtape.renderer.font.Font
import cicadas.mixtape.renderer.mixins.accessors.ItemStackRenderStateAccessor
import cicadas.mixtape.renderer.mixins.accessors.LayerRenderStateAccessor
import cicadas.mixtape.renderer.mixins.accessors.ModelPartAccessor
import cicadas.mixtape.renderer.objects.ui.Gradient
import cicadas.mixtape.renderer.objects.ui.Radius
import cicadas.mixtape.renderer.objects.ui.Squirt
import cicadas.mixtape.renderer.pass.KawasePass
import cicadas.mixtape.renderer.shader.CicadasPipelines
import cicadas.mixtape.renderer.shader.data.LightingData
import cicadas.mixtape.renderer.shader.data.LiquidData
import cicadas.mixtape.renderer.shader.data.ScreenData
import cicadas.mixtape.renderer.shader.data.ShadowData
import cicadas.mixtape.renderer.shader.sampler.CustomSampler
import cicadas.mixtape.renderer.shader.uniform.impl.LightingUniform
import cicadas.mixtape.renderer.shader.uniform.impl.LiquidUniform
import cicadas.mixtape.renderer.shader.uniform.impl.ScreenUniform
import cicadas.mixtape.renderer.shader.uniform.impl.ShadowUniform
import cicadas.mixtape.renderer.svg.SVGManager
import cicadas.mixtape.renderer.svg.SVGTexture
import cicadas.mixtape.renderer.utility.color.ShaderColor
import cicadas.mixtape.renderer.utility.scissor.ScissorUtility
import com.github.weisj.jsvg.view.FloatSize
import com.mojang.blaze3d.textures.FilterMode
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.builders.UVPair
import net.minecraft.client.renderer.entity.ItemRenderer
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import net.minecraft.client.renderer.item.ItemStackRenderState
import net.minecraft.client.renderer.item.TrackingItemStackRenderState
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.util.RandomSource
import net.minecraft.util.Util
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import org.joml.Matrix4f
import org.joml.Vector3f
import java.awt.Color
import kotlin.jvm.optionals.getOrElse

object Renderer2D : BatchRenderer() {
    private val shaderColor = ShaderColor()

    fun currentColor() = shaderColor.current()

    fun setColor(color: Color) = shaderColor.set(color)

    fun backupColor() = shaderColor.backup()

    fun resetColor() = shaderColor.reset()

    fun drawRect(
        context: UIContext,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.POSITION_COLOR_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .slice(context.projection())
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, 0f).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, 0f).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          0f).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          0f).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawRoundedRect(
        context: UIContext,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius,
        gradient: Gradient,
        squirt: Squirt = Squirt.EMPTY
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.RECT_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .slice(context.projection())
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, width, height, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, width, height, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          width, height, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          width, height, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawShadow(
        context: UIContext,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        power: Float,
        radius: Radius,
        gradient: Gradient,
        squirt: Squirt = Squirt.EMPTY
    ) {
        val x = x - power
        val y = y - power
        val width = width + (power * 2f)
        val height = height + (power * 2f)
        val radius = Radius(radius.leftBottomRadius + power, radius.leftTopRadius + power, radius.rightTopRadius + power, radius.rightBottomRadius + power)

        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.SHADOW_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .slice(context.projection())
                .slice(ShadowUniform.update(ShadowData(power)))
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, width, height, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, width, height, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          width, height, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          width, height, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawTexture(
        context: UIContext,
        texture: AbstractTexture,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient = Gradient.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.POSITION_TEXTURE_COLOR_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, texture.textureView, filterMode))
                .slice(context.projection())
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, 0f).setUv(0f, 1f).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, 0f).setUv(1f, 1f).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          0f).setUv(1f, 0f).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          0f).setUv(0f, 0f).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawTexture(
        context: UIContext,
        id: Identifier,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient = Gradient.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = drawTexture(context, mc.textureManager.getTexture(id), x, y, width, height, gradient, filterMode)

    fun drawRoundedTexture(
        context: UIContext,
        texture: AbstractTexture,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.TEXTURE_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, texture.textureView, filterMode))
                .slice(context.projection())
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, width, height, 0f, 1f, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, width, height, 1f, 1f, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          width, height, 1f, 0f, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          width, height, 0f, 0f, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawRoundedTexture(
        context: UIContext,
        id: Identifier,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = drawRoundedTexture(context, mc.textureManager.getTexture(id), x, y, width, height, radius, gradient, squirt, filterMode)

    fun drawRoundedBlur(
        context: UIContext,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.BLUR_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, KawasePass.texture(), FilterMode.LINEAR))
                .slice(context.projection())
                .slice(ScreenUniform.update(ScreenData(mainTarget.screenSize)))
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, width, height, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, width, height, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          width, height, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          width, height, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawLiquidGlass(
        context: UIContext,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        power: Float,
        clean: Boolean,
        radius: Radius,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.LIQUID_GLASS)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, if (clean) mainTarget.colorTextureView else KawasePass.texture(), FilterMode.LINEAR))
                .slice(context.projection())
                .slice(LiquidUniform.update(LiquidData(power)))
                .slice(ScreenUniform.update(ScreenData(mainTarget.screenSize)))
                .vertex {
                    it.addVertex(context.matrix4f(), x,         y + height, width, height, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y + height, width, height, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x + width, y,          width, height, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                    it.addVertex(context.matrix4f(), x,         y,          width, height, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)
                    4
                }
                .build()
        )
    }

    fun drawText(
        context: UIContext,
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) {
        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.MSDF_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, font.textureView(), FilterMode.LINEAR))
                .slice(context.projection())
                .slice(font.uniform())
                .vertex { font.glyphs(it, context.matrix4f(), text, x, y, color.mul(currentColor())) }
                .build()
        )
    }

    fun drawText(
        context: UIContext,
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = drawText(context, font, Component.literal(text), x, y, color)

    fun drawCenteredText(
        context: UIContext,
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = drawText(context, font, text, x - font.getWidth(text) / 2f, y, color)

    fun drawCenteredText(
        context: UIContext,
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = drawText(context, font, text, x - font.getWidth(text) / 2f, y, color)

    fun drawRightText(
        context: UIContext,
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = drawText(context, font, text, x - font.getWidth(text), y, color)

    fun drawRightText(
        context: UIContext,
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = drawText(context, font, text, x - font.getWidth(text), y, color)

    fun drawVector(
        context: UIContext,
        texture: SVGTexture,
        x: Float,
        y: Float,
        gradient: Gradient = Gradient.EMPTY
    ) = drawTexture(context, texture, x, y, texture.width(), texture.height(), gradient, FilterMode.LINEAR)

    fun drawVector(
        context: UIContext,
        id: Identifier,
        size: FloatSize,
        x: Float,
        y: Float,
        gradient: Gradient = Gradient.EMPTY
    ) = drawVector(context, SVGManager.getTexture(id, size), x, y, gradient)

    fun drawItem(
        context: UIContext,
        stack: ItemStack,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {
        if (stack.isEmpty) {
            return
        }

        val state = TrackingItemStackRenderState()
        mc.itemModelResolver.updateForTopItem(state, stack, ItemDisplayContext.GUI, level, player, 0)

        context.push()
        context.move(x + width / 2f, y + height / 2f, 0f)
        context.scale(width, -height, width)

        drawLayers(context, state)
        drawGlint(context, state)

        context.pop()
    }

    fun drawLayers(
        context: UIContext,
        state: TrackingItemStackRenderState
    ) {
        val count = (state as ItemStackRenderStateAccessor).activeLayerCount
        val layers = (state as ItemStackRenderStateAccessor).layers
        val atlas = mc.textureManager.getTexture(state.pickParticleIcon(RandomSource.create())?.atlasLocation() ?: return)

        val matrix4f = if (state.usesBlockLight()) {
            Matrix4f()
                .scaling(1f, -1f, 1f)
                .rotateYXZ(1.0821041f, 3.2375858f, 0f)
                .rotateYXZ((-Math.PI / 8f).toFloat(), (Math.PI * 3f / 4f).toFloat(), 0f)
        } else {
            Matrix4f()
                .rotationY((-Math.PI / 8f).toFloat())
                .rotateX((Math.PI * 3f / 4f).toFloat())
        }

        val diffuse0 = Vector3f(0.2f, 1f, -0.7f).normalize()
        val diffuse1 = Vector3f(-0.2f, 1f, 0.7f).normalize()

        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.ITEMS_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, atlas.textureView, FilterMode.NEAREST))
                .slice(context.projection())
                .slice(LightingUniform.update(
                    LightingData(
                        matrix4f.transformDirection(diffuse0, Vector3f()),
                        matrix4f.transformDirection(diffuse1, Vector3f())
                    )
                ))
                .vertex {
                    var vertices = 0

                    for (i in 0 until count) {
                        val layer = layers[i] as LayerRenderStateAccessor
                        val quads = layer.quads
                        val tints = layer.tintLayers
                        val transform = layer.transform

                        context.push()

                        transform.apply(false, context.pose())

                        quads.forEach { q ->
                            var red = 255
                            var green = 255
                            var blue = 255
                            var alpha = 255

                            if (q.isTinted && q.tintIndex >= 0 && q.tintIndex < tints.size) {
                                val color = tints[q.tintIndex]
                                red = ARGB.red(color)
                                green = ARGB.green(color)
                                blue = ARGB.blue(color)
                                alpha = ARGB.alpha(color)
                            }

                            val color = Color(red, green, blue, alpha).mul(currentColor())
                            val argb = ARGB.color(color.alpha, color.red, color.green, color.blue)
                            val vector = context.pose().transformNormal(q.direction.unitVec3f, Vector3f())

                            for (i in 0 until 4) {
                                val pos = q.position(i)
                                val uv = q.packedUV(i)

                                it.addVertex(context.matrix4f(), pos.x(), pos.y(), pos.z())
                                    .setUv(UVPair.unpackU(uv), UVPair.unpackV(uv))
                                    .setColor(argb)
                                    .setNormal(vector.x, vector.y, vector.z)
                            }

                            vertices += 4
                        }

                        context.pop()
                    }

                    vertices
                }
                .build()
        )
    }

    fun drawGlint(
        context: UIContext,
        state: TrackingItemStackRenderState
    ) {
        val count = (state as ItemStackRenderStateAccessor).activeLayerCount
        val layers = (state as ItemStackRenderStateAccessor).layers
        val glint = mc.textureManager.getTexture(ItemRenderer.ENCHANTED_GLINT_ITEM)

        if (layers.all { (it as LayerRenderStateAccessor).foilType == ItemStackRenderState.FoilType.NONE }) {
            return
        }

        val ms = (Util.getMillis() * mc.options.glintSpeed().get() * 8f).toFloat()
        val x = (ms % 110000L) / 110000f
        val y = (ms % 30000L) / 30000f
        val matrix = Matrix4f()
            .translation(-x, y, 0f)
            .rotateZ((Math.PI / 18f).toFloat())
            .scale(0.16f)

        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.GLINT_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, glint.textureView, FilterMode.LINEAR, true))
                .slice(context.projection())
                .vertex {
                    var vertices = 0

                    for (i in 0 until count) {
                        val layer = layers[i] as LayerRenderStateAccessor
                        val quads = layer.quads
                        val transform = layer.transform

                        if (layer.foilType == ItemStackRenderState.FoilType.NONE) {
                            continue
                        }

                        context.push()

                        transform.apply(false, context.pose())

                        quads.forEach { q ->
                            for (i in 0 until 4) {
                                val pos = q.position(i)
                                val uv = matrix.transformPosition(pos.x(), pos.y(), pos.z(), Vector3f())

                                it.addVertex(context.matrix4f(), pos.x(), pos.y(), pos.z())
                                    .setUv(uv.x, uv.y)
                                    .setColor(currentColor().rgb)
                            }

                            vertices += 4
                        }

                        context.pop()
                    }

                    vertices
                }
                .build()
        )
    }

    fun drawEffect(
        context: UIContext,
        instance: MobEffectInstance,
        x: Float,
        y: Float,
        width: Float,
        height: Float
    ) {
        val sprite = instance.effect.unwrapKey()
            .map { it.identifier() }
            .map { it.withPrefix("textures/mob_effect/").withSuffix(".png") }
            .getOrElse { MissingTextureAtlasSprite.getLocation() }

        drawTexture(context, sprite, x, y, width, height, Gradient.EMPTY)
    }

    fun drawHead(
        context: UIContext,
        entity: LivingEntity,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
    ) {
        val renderer = mc.entityRenderDispatcher.getRenderer(entity) as LivingEntityRenderer<LivingEntity, LivingEntityRenderState, *>
        val state = renderer.createRenderState()
        renderer.extractRenderState(entity, state, 1f)

        val texture = mc.textureManager.getTexture(renderer.getTextureLocation(state))
        val model = renderer.model

        val rootPart = model.root() as ModelPartAccessor
        val headPart = rootPart.children["head"] ?: rootPart.children["cube"] ?: model.root()
        val childrenParts = (headPart as ModelPartAccessor).children.values
        val allParts = arrayListOf<ModelPart>()
        val triples = arrayListOf<Triple<ModelPart.Cube, Float, Float>>()

        allParts.add(headPart)
        allParts.addAll(childrenParts)
        allParts.forEach {
            (it as ModelPartAccessor).cubes.forEach { cube ->
                triples.add(Triple(cube, it.x, it.y))
            }
        }

        if (triples.isEmpty()) {
            return
        }

        batching.add(
            Batched.builder()
                .matrix4f(context.matrix4f())
                .pipeline(CicadasPipelines.TEXTURE_PIPELINE)
                .scissorState(ScissorUtility.copyState())
                .sampler(CustomSampler(0, texture.textureView, FilterMode.NEAREST))
                .slice(context.projection())
                .vertex {
                    var vertices = 0
                    val headCube = headPart.cubes.first()
                    val headTriple = triples.first()
                    val headW = headCube.maxX - headCube.minX
                    val headH = headCube.maxY - headCube.minY

                    triples.forEach { (cube, offsetX, offsetY) ->
                        val polygon = cube.polygons.firstOrNull { p -> p.normal.z() < -0.5f } ?: return@forEach
                        val u0 = polygon.vertices[1].u
                        val v0 = polygon.vertices[1].v
                        val u1 = polygon.vertices[3].u
                        val v1 = polygon.vertices[3].v

                        val offsetX = offsetX - headTriple.second
                        val offsetY = offsetY - headTriple.third
                        val deltaX = (cube.minX + offsetX - headCube.minX) / headW
                        val deltaY = (cube.minY + offsetY - headCube.minY) / headH
                        val deltaW = (cube.maxX - cube.minX) / headW
                        val deltaH = (cube.maxY - cube.minY) / headH

                        val x = x + deltaX * width
                        val y = y + deltaY * height
                        val width = deltaW * width
                        val height = deltaH * height
                        val radius = if (cube == headCube) radius else Radius.EMPTY
                        val squirt = if (cube == headCube) squirt else Squirt.EMPTY

                        it.addVertex(context.matrix4f(), x,         y + height, width, height, u0, v1, radius.leftBottomRadius,  squirt.leftBottomSquirt).setColor(gradient.leftBottomColor.mul(currentColor()).rgb)
                        it.addVertex(context.matrix4f(), x + width, y + height, width, height, u1, v1, radius.rightBottomRadius, squirt.rightBottomSquirt).setColor(gradient.rightBottomColor.mul(currentColor()).rgb)
                        it.addVertex(context.matrix4f(), x + width, y,          width, height, u1, v0, radius.rightTopRadius,    squirt.rightTopSquirt).setColor(gradient.rightTopColor.mul(currentColor()).rgb)
                        it.addVertex(context.matrix4f(), x,         y,          width, height, u0, v0, radius.leftTopRadius,     squirt.leftTopSquirt).setColor(gradient.leftTopColor.mul(currentColor()).rgb)

                        vertices += 4
                    }

                    vertices
                }
                .build()
        )
    }
}