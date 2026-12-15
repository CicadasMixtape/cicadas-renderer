package cicadas.mixtape.renderer.shader.uniform.impl

import cicadas.mixtape.renderer.shader.data.LightingData
import cicadas.mixtape.renderer.shader.uniform.api.CustomUniform
import com.mojang.blaze3d.buffers.Std140SizeCalculator

object LightingUniform : CustomUniform<LightingData>(
    "Lighting",
    Std140SizeCalculator().putVec3().putVec3().get()
)