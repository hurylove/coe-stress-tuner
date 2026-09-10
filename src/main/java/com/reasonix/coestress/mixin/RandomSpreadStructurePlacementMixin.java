package com.reasonix.coestress.mixin;

import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Disabled: This mixin previously modified spacing/separation for ALL
 * RandomSpreadStructurePlacement instances, inadvertently affecting vanilla
 * structures (ruined portals, villages, etc.) and causing excessive structure
 * generation and slow chunk loading.
 * 
 * The density scaling is now applied only to COE ore-vein placements in
 * {@link OreDataMixin} and {@link RandomSpreadGeneratorMixin}.
 */
@Mixin(RandomSpreadStructurePlacement.class)
public abstract class RandomSpreadStructurePlacementMixin {
    // No-op: scaling moved to OreDataMixin and RandomSpreadGeneratorMixin
}
