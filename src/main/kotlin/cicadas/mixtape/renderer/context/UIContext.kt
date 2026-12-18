package cicadas.mixtape.renderer.context

import cicadas.mixtape.renderer.font.Font
import cicadas.mixtape.renderer.objects.ui.Gradient
import cicadas.mixtape.renderer.objects.ui.Radius
import cicadas.mixtape.renderer.objects.ui.Squirt
import cicadas.mixtape.renderer.shader.projection.Projection
import cicadas.mixtape.renderer.svg.SVGTexture
import cicadas.mixtape.renderer.utility.render.Renderer2D
import com.github.weisj.jsvg.view.FloatSize
import com.mojang.blaze3d.textures.FilterMode
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.MouseHandler
import net.minecraft.client.renderer.texture.AbstractTexture
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import org.joml.Quaternionf
import java.awt.Color

open class UIContext protected constructor(
    protected val stack: PoseStack,
    protected val projection: Projection,
    private val handler: MouseHandler?,
    private val inLevel: () -> Boolean
) {
    companion object {
        @JvmStatic
        fun create(stack: PoseStack, projection: Projection, handler: MouseHandler?, inLevel: () -> Boolean) = UIContext(stack, projection, handler, inLevel)
    }

    fun push() = stack.pushPose()

    fun pop() = stack.popPose()

    fun move(x: Float, y: Float, z: Float = 0f) = stack.translate(x, y, z)

    fun scale(x: Float, y: Float, z: Float = 1f) = stack.scale(x, y, z)

    fun rotate(quaternion: Quaternionf) = stack.mulPose(quaternion)

    fun centeredScale(scale: Float, x: Float, y: Float) {
        move(x, y)
        scale(scale, scale)
        move(-x, -y)
    }

    fun centeredRotate(quaternion: Quaternionf, x: Float, y: Float) {
        move(x, y)
        rotate(quaternion)
        move(-x, -y)
    }

    fun mouseX() = if (handler == null) 0f else handler.xpos().toFloat() / 2f

    fun mouseY() = if (handler == null) 0f else handler.ypos().toFloat() / 2f

    fun level() = inLevel()

    fun currentColor() = Renderer2D.currentColor()

    fun setColor(color: Color) = Renderer2D.setColor(color)

    fun backupColor() = Renderer2D.backupColor()

    fun resetColor() = Renderer2D.resetColor()

    fun stack() = stack

    fun pose() = stack.last()

    fun matrix4f() = stack.last().pose()

    fun projection() = projection.uniform()

    fun drawRect(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient
    ) = Renderer2D.drawRect(this, x, y, width, height, gradient)

    fun drawRoundedRect(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius,
        gradient: Gradient,
        squirt: Squirt = Squirt.EMPTY
    ) = Renderer2D.drawRoundedRect(this, x, y, width, height, radius, gradient, squirt)

    fun drawShadow(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        power: Float,
        radius: Radius,
        gradient: Gradient,
        squirt: Squirt = Squirt.EMPTY
    ) = Renderer2D.drawShadow(this, x, y, width, height, power, radius, gradient, squirt)

    fun drawTexture(
        texture: AbstractTexture,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient = Gradient.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawTexture(this, texture, x, y, width, height, gradient, filterMode)

    fun drawTexture(
        id: Identifier,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient = Gradient.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawTexture(this, id, x, y, width, height, gradient, filterMode)

    fun drawRoundedTexture(
        texture: AbstractTexture,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawRoundedTexture(this, texture, x, y, width, height, radius, gradient, squirt, filterMode)

    fun drawRoundedTexture(
        id: Identifier,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawRoundedTexture(this, id, x, y, width, height, radius, gradient, squirt, filterMode)

    fun drawRoundedBlur(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY
    ) = Renderer2D.drawRoundedBlur(this, x, y, width, height, radius, gradient, squirt)

    fun drawLiquidGlass(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        power: Float,
        clean: Boolean,
        radius: Radius,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY
    ) = Renderer2D.drawLiquidGlass(this, x, y, width, height, power, clean, radius, gradient, squirt)

    fun drawText(
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawText(this, font, text, x, y, color)

    fun drawText(
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawText(this, font, text, x, y, color)

    fun drawCenteredText(
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawCenteredText(this, font, text, x, y, color)

    fun drawCenteredText(
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawCenteredText(this, font, text, x, y, color)

    fun drawRightText(
        font: Font,
        text: Component,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawRightText(this, font, text, x, y, color)

    fun drawRightText(
        font: Font,
        text: String,
        x: Float,
        y: Float,
        color: Color = Color.WHITE
    ) = Renderer2D.drawRightText(this, font, text, x, y, color)

    fun drawVector(
        texture: SVGTexture,
        x: Float,
        y: Float,
        gradient: Gradient = Gradient.EMPTY
    ) = Renderer2D.drawVector(this, texture, x, y, gradient)

    fun drawVector(
        id: Identifier,
        size: FloatSize,
        x: Float,
        y: Float,
        gradient: Gradient = Gradient.EMPTY
    ) = Renderer2D.drawVector(this, id, size, x, y, gradient)

    fun drawItem(
        stack: ItemStack,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawItem(this, stack, x, y, width, height, filterMode)

    fun drawEffect(
        instance: MobEffectInstance,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        gradient: Gradient = Gradient.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawEffect(this, instance, x, y, width, height, gradient, filterMode)

    fun drawAvatar(
        player: Player,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Radius = Radius.EMPTY,
        gradient: Gradient = Gradient.EMPTY,
        squirt: Squirt = Squirt.EMPTY,
        filterMode: FilterMode = FilterMode.NEAREST
    ) = Renderer2D.drawAvatar(this, player, x, y, width, height, radius, gradient, squirt, filterMode)

    open fun update() = Renderer2D.update()
}