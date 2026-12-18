package cicadas.mixtape.renderer.testmod

import cicadas.mixtape.renderer.CicadasRenderer
import cicadas.mixtape.renderer.context.LevelContext
import cicadas.mixtape.renderer.events.Render2DCallback
import cicadas.mixtape.renderer.testmod.font.Fonts
import cicadas.mixtape.renderer.objects.level.DefaultBox
import cicadas.mixtape.renderer.objects.level.DefaultOutline
import cicadas.mixtape.renderer.objects.ui.Gradient
import cicadas.mixtape.renderer.objects.ui.Radius
import cicadas.mixtape.renderer.objects.ui.Squirt
import cicadas.mixtape.renderer.context.UIContext
import cicadas.mixtape.renderer.events.Render3DCallback
import cicadas.mixtape.renderer.objects.level.VoxelBox
import cicadas.mixtape.renderer.objects.level.VoxelOutline
import cicadas.mixtape.renderer.testmod.api.init
import cicadas.mixtape.renderer.testmod.api.level
import cicadas.mixtape.renderer.testmod.api.mc
import cicadas.mixtape.renderer.testmod.api.withAlpha
import com.github.weisj.jsvg.view.FloatSize
import net.fabricmc.api.ModInitializer
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import java.awt.Color

object Testmod : ModInitializer {
    private val COLOR = Color(255, 100, 100)
    private val SQUIRT = Squirt(10f, 15f, 5f, 15f)
    private val RADIUS = Radius(15f, 25f, 10f, 25f)
    private val GRADIENT = Gradient.Vertical(Color.WHITE, COLOR)

    override fun onInitialize() {
        // Нужно, чтобы при первом кадре отрисовки не было пролага
        // Опционально
        CicadasRenderer.initialization { Fonts.init() }

        Render2DCallback.EVENT.register {
            onRender2D(it)
        }

        Render3DCallback.EVENT.register {
            onRender3D(it)
        }
    }

    private fun onRender2D(context: UIContext) {
        if (!context.level()) {
            return
        }

        var x = 25f
        context.drawRoundedRect(x, 25f, 100f, 100f, RADIUS, GRADIENT)
        context.drawRect(x, 150f, 100f, 100f, GRADIENT)
        context.drawRoundedRect(x, 275f, 100f, 100f, RADIUS, GRADIENT, SQUIRT)
        context.drawShadow(x + 15f, 415f, 70f, 70f, 30f, Radius.All(15f), Gradient.All(Color.BLACK.withAlpha(150)))

        x += 125f
        context.drawRoundedTexture(id("textures/kot.png"), x, 25f, 100f, 100f, RADIUS)
        context.drawTexture(id("textures/kot.png"), x, 150f, 100f, 100f)
        context.drawText(Fonts.BOLD.getFont(25f), getText(), 150f, 275f)
        context.drawText(Fonts.ROUNDED_BOLD.getFont(25f), getText(), 150f, 400f)

        x += 125f
        context.drawRoundedBlur(x, 25f, 100f, 100f, RADIUS)
        context.drawLiquidGlass(x, 150f, 100f, 100f, 15f, true, RADIUS)
        context.drawLiquidGlass(x, 275f, 100f, 100f, 15f, false, RADIUS)

        x += 125f
        context.drawVector(id("vector/cloud.svg"), FloatSize(100f, 100f), x, 25f)
        context.drawVector(id("vector/cloud.svg"), FloatSize(50f, 50f), x, 150f)

        x += 125f
        context.drawItem(ItemStack(Items.ENCHANTED_GOLDEN_APPLE), x, 25f, 100f, 100f)
        context.drawEffect(MobEffectInstance(MobEffects.BLINDNESS), x, 150f, 100f, 100f)
        context.drawAvatar(mc.player!!, x, 275f, 100f, 100f, Radius.All(15f), Gradient.EMPTY, Squirt.All(7.5f))
    }

    private fun onRender3D(context: LevelContext) {
        val result = mc.hitResult ?: return

        if (result.type == HitResult.Type.MISS) {
            return
        }

        when (result) {
            is BlockHitResult -> {
                val pos = result.blockPos
                val state = level.getBlockState(pos)
                val shape = state.getShape(level, pos)

                context.drawVoxelBox(VoxelBox(pos, shape, COLOR.withAlpha(100)))
                context.drawVoxelOutline(VoxelOutline(pos, shape, COLOR, 3f))
            }

            is EntityHitResult -> {
                val entity = result.entity
                val aabb = entity.boundingBox

                context.drawDefaultBox(DefaultBox(aabb, COLOR.withAlpha(100)))
                context.drawDefaultOutline(DefaultOutline(aabb, COLOR, 3f))
            }
        }
    }

    fun getText(): Component {
        val white = Component.literal("White\n").withStyle(ChatFormatting.WHITE)
        val red = Component.literal("Red\n").withStyle(ChatFormatting.RED)
        val green = Component.literal("Green\n").withStyle(ChatFormatting.GREEN)
        val blue = Component.literal("Blue").withStyle(ChatFormatting.BLUE)
        return white.append(red).append(green).append(blue)
    }

    fun id(string: String) = Identifier.fromNamespaceAndPath("testmod", string)
}