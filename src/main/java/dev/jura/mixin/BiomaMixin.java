package dev.jura.mixin;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forca a Floresta de Jura em volta de 0,0 (um pouco maior para o leste). */
@Mixin(MultiNoiseBiomeSource.class)
public class BiomaMixin {

    @Inject(method = "getNoiseBiome(IIILnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/core/Holder;",
            at = @At("RETURN"), cancellable = true)
    private void juramapa$forcar(int qx, int qy, int qz, Climate.Sampler sampler,
                                 CallbackInfoReturnable<Holder<Biome>> cir) {
        // coordenadas de bioma = blocos / 4
        long x = qx * 4L;
        long z = qz * 4L;
        // elipse: 4000 blocos a oeste/norte/sul e 6000 a leste
        double dx = x / (x > 0 ? 6000.0 : 4000.0);
        double dz = z / 4000.0;
        double d = dx * dx + dz * dz;
        if (d > 1.0) return;

        Holder<Biome> original = cir.getReturnValue();
        // nao mexe no Nether nem nos biomas de caverna
        if (!original.is(BiomeTags.IS_OVERWORLD)) return;
        if (original.is(Biomes.LUSH_CAVES) || original.is(Biomes.DRIPSTONE_CAVES)
                || original.is(Biomes.DEEP_DARK)) return;

        ResourceKey<Biome> alvo = d < 0.5 ? Biomes.DARK_FOREST : Biomes.OLD_GROWTH_SPRUCE_TAIGA;
        for (Holder<Biome> h : ((BiomeSource) (Object) this).possibleBiomes()) {
            if (h.is(alvo)) {
                cir.setReturnValue(h);
                return;
            }
        }
    }
}
