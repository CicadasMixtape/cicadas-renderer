package cicadas.mixtape.renderer.api

import cicadas.mixtape.renderer.ducks.LevelRendererDuck
import net.minecraft.client.Minecraft

internal inline val mc get() = Minecraft.getInstance()
internal inline val player get() = mc.player!!
internal inline val level get() = mc.level!!

internal inline val window get() = mc.window
internal inline val mainTarget get() = mc.mainRenderTarget
internal inline val frustum get() = (mc.levelRenderer as LevelRendererDuck).`cicadas$getFrustum`()!!