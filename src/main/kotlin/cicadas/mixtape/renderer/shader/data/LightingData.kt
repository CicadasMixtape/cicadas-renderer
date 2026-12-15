package cicadas.mixtape.renderer.shader.data

import com.mojang.blaze3d.buffers.Std140Builder
import net.minecraft.client.renderer.DynamicUniformStorage
import org.joml.Vector3f
import java.nio.ByteBuffer

data class LightingData(val direction0: Vector3f, val direction1: Vector3f) : DynamicUniformStorage.DynamicUniform {
    override fun write(buffer: ByteBuffer) {
        Std140Builder.intoBuffer(buffer).putVec3(direction0).putVec3(direction1)
    }
}