package cicadas.mixtape.renderer.shader.sampler

import com.mojang.blaze3d.textures.FilterMode
import com.mojang.blaze3d.textures.GpuTextureView

data class CustomSampler(
    val name: String,
    val texture: GpuTextureView?,
    val filter: FilterMode,
    val repeat: Boolean = false
) {
    constructor(index: Int, texture: GpuTextureView?, filter: FilterMode, repeat: Boolean = false) : this("Sampler$index", texture, filter, repeat)
}