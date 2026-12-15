package cicadas.mixtape.renderer.mixins.accessors;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface LayerRenderStateAccessor {
    @Accessor("quads") @NotNull List<BakedQuad> getQuads();
    @Accessor("tintLayers") int @NotNull [] getTintLayers();
    @Accessor("transform") ItemTransform getTransform();
    @Accessor("foilType") ItemStackRenderState.FoilType getFoilType();
}